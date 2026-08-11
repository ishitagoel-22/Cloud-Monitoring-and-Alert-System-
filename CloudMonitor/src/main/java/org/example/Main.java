package org.example;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ec2.*;
import software.amazon.awssdk.services.ec2.model.*;
import software.amazon.awssdk.services.cloudwatch.*;
import software.amazon.awssdk.services.cloudwatch.model.*;
import software.amazon.awssdk.services.sns.*;
import software.amazon.awssdk.services.sns.model.*;

import java.time.Instant;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Main {

    static String ARN =
            "arn:aws:sns:ap-southeast-2"
                    + ":620057207301:CloudAlerts";

    static String PATH =
            "D:\\User Data\\Desktop\\"
                    + "CloudProject\\data.json";

    // Get metric from CloudWatch
    static double getMetric(
            CloudWatchClient cw,
            String value,
            String namespace,
            String metricName,
            String dimensionName) {

        try {
            var r = cw.getMetricStatistics(
                    GetMetricStatisticsRequest
                            .builder()
                            .namespace(namespace)
                            .metricName(metricName)
                            .dimensions(
                                    Dimension.builder()
                                            .name(dimensionName)
                                            .value(value)
                                            .build())
                            .startTime(Instant.now()
                                    .minusSeconds(300))
                            .endTime(Instant.now())
                            .period(300)
                            .statistics(Statistic.AVERAGE)
                            .build());

            if (!r.datapoints().isEmpty()) {
                return Math.round(
                        r.datapoints().get(0)
                                .average() * 10.0) / 10.0;
            }
        } catch (Exception e) {}
        return 0.0;
    }

    public static void main(String[] args)
            throws Exception {

        var ec2 = Ec2Client.builder()
                .region(Region.AP_SOUTHEAST_2)
                .build();
        var cw = CloudWatchClient.builder()
                .region(Region.AP_SOUTHEAST_2)
                .build();
        var sns = SnsClient.builder()
                .region(Region.AP_SOUTHEAST_2)
                .build();

        System.out.println("Started!");

        while (true) {

            StringBuilder list =
                    new StringBuilder();
            int running = 0;
            String alert = "All Normal";
            String time =
                    new SimpleDateFormat("hh:mm a")
                            .format(new Date());

            for (Reservation res :
                    ec2.describeInstances()
                            .reservations()) {
                for (Instance inst :
                        res.instances()) {

                    String id =
                            inst.instanceId();
                    String st =
                            inst.state()
                                    .nameAsString();

                    // CPU
                    double cpu = getMetric(
                            cw, id,
                            "AWS/EC2",
                            "CPUUtilization",
                            "InstanceId");

                    // Memory
                    double memory = getMetric(
                            cw,
                            inst.privateDnsName(),
                            "CWAgent",
                            "mem_used_percent",
                            "host");

                    // ✅ FIXED DISK (only change)
                    double disk = 0.0;
                    try {
                        var r = cw.getMetricStatistics(
                                GetMetricStatisticsRequest.builder()
                                        .namespace("CWAgent")
                                        .metricName("disk_used_percent")
                                        .dimensions(
                                                Dimension.builder().name("path").value("/").build(),
                                                Dimension.builder().name("device").value("nvme0n1p1").build(),
                                                Dimension.builder().name("fstype").value("xfs").build(),
                                                Dimension.builder().name("host")
                                                        .value(inst.privateDnsName()).build()
                                        )
                                        .startTime(Instant.now().minusSeconds(300))
                                        .endTime(Instant.now())
                                        .period(300)
                                        .statistics(Statistic.AVERAGE)
                                        .build());

                        if (!r.datapoints().isEmpty()) {
                            disk = Math.round(
                                    r.datapoints().get(0).average() * 10.0) / 10.0;
                        }
                    } catch (Exception e) {}

                    if (st.equals("running"))
                        running++;

                    // Alert
                    if (cpu > 30) {
                        alert = "CPU High: "
                                + cpu + "%";
                        try {
                            sns.publish(
                                    PublishRequest.builder()
                                            .topicArn(ARN)
                                            .subject("🚨 Alert!")
                                            .message(
                                                    "CPU HIGH!\n"
                                                            + "Server: " + id + "\n"
                                                            + "CPU: " + cpu + "%\n"
                                                            + "Memory: " + memory + "%\n"
                                                            + "Disk: " + disk + "%")
                                            .build());
                        } catch (Exception e) {}
                    }

                    list.append(
                            "{\"id\":\"" + id + "\","
                                    + "\"status\":\"" + st + "\","
                                    + "\"cpu\":" + cpu + ","
                                    + "\"memory\":" + memory + ","
                                    + "\"disk\":" + disk + "},");
                }
            }

            String s = list.toString();
            if (s.endsWith(","))
                s = s.substring(
                        0, s.length() - 1);

            String json =
                    "{\"running\":" + running + ","
                            + "\"servers\":[" + s + "],"
                            + "\"alerts\":["
                            + "{\"msg\":\"" + alert + "\","
                            + "\"time\":\"" + time + "\"}"
                            + "]}";

            FileWriter f =
                    new FileWriter(PATH);
            f.write(json);
            f.close();

            System.out.println(
                    "Running: " + running);
            System.out.println(
                    "Updated! Wait 60s\n");

            Thread.sleep(60000);
        }
    }
}