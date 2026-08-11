// Live Clock
setInterval(function() {
  document.getElementById("clock")
    .innerText = new Date()
    .toLocaleTimeString();
}, 1000);

// Make bar HTML
function makeBar(label, val, color) {
  return "<div class='bar-label'>"
    + "<span>" + label + "</span>"
    + "<span>" + val + "%</span>"
    + "</div>"
    + "<div class='track'>"
    + "<div class='bar' style='"
    + "width:" + val + "%;"
    + "background:" + color + "'>"
    + "</div></div>";
}

// Get color based on value
function getColor(val) {
  if(val > 80) return "#ff4444";
  if(val > 50) return "#ffaa00";
  return "#00ff88";
}

// Load Real Data
function loadData() {
  fetch("data.json")
  .then(r => r.json())
  .then(function(d) {

    // Cards
    document.getElementById("total")
      .innerText = d.servers.length;
    document.getElementById("run")
      .innerText = d.running;
    document.getElementById("alc")
      .innerText = d.alerts.length;

    // Servers
    var sh = "";
    d.servers.forEach(function(s, i) {
      var c = s.status == "running"
        ? "#00ff88" : "#ff4444";
      var t = s.status == "running"
        ? "● Running" : "● Stopped";
      sh += "<div class='row'>"
        + "<span><b>Server " + (i+1)
        + "</b> | " + s.id + "</span>"
        + "<span style='color:"+c+"'>"
        + t + "</span></div>";
    });
    document.getElementById("serverList")
      .innerHTML = sh;

    // CPU
    var cpu = "";
    d.servers.forEach(function(s, i) {
      cpu += makeBar(
        "Server "+(i+1),
        s.cpu,
        getColor(s.cpu));
    });
    document.getElementById("cpuBars")
      .innerHTML = cpu;

    // Memory
    var mem = "";
    d.servers.forEach(function(s, i) {
      mem += makeBar(
        "Server "+(i+1),
        s.memory,
        getColor(s.memory));
    });
    document.getElementById("memBars")
      .innerHTML = mem;

    // Disk
    var disk = "";
    d.servers.forEach(function(s, i) {
      disk += makeBar(
        "Server "+(i+1),
        s.disk,
        getColor(s.disk));
    });
    document.getElementById("diskBars")
      .innerHTML = disk;

    // Alerts
    var ah = "";
    d.alerts.forEach(function(a) {
      var isAlert =
        a.msg != "All Normal";
      ah += "<div class='row'>"
        + "<span>"
        + (isAlert ? "🚨 " : "✅ ")
        + a.msg + "</span>"
        + "<span class='grey'>"
        + a.time + "</span></div>";
    });
    document.getElementById("alerts")
      .innerHTML = ah;
  });
}

loadData();
setInterval(loadData, 30000);