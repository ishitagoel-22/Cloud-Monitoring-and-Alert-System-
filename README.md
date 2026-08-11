# Cloud Monitoring System

## Overview
This project is a Cloud Monitoring System that helps in tracking system performance in real time. It is built using a Java backend and a simple web-based frontend. The system connects with AWS services to fetch data like CPU usage and memory usage, and displays it on a dashboard.

The main idea behind this project is to understand how cloud services and backend systems work together to monitor resources and present useful information to the user.

## Objective
The objective of this project is to build a simple and functional monitoring tool that can fetch system data from the cloud and display it in an easy-to-understand format. It also demonstrates the integration of frontend, backend, and cloud services in one application.

## Features
- Displays system performance data such as CPU and memory usage  
- Fetches real-time data using AWS services  
- Simple and clean dashboard interface  
- Separate backend and frontend structure for better understanding  

## Technology Stack
- Frontend: HTML, CSS, JavaScript  
- Backend: Java (developed using IntelliJ IDEA)  
- Cloud: AWS (EC2, CloudWatch, SNS)  

## How It Works
The backend is responsible for connecting with AWS services and collecting system data. This data is then processed and made available to the frontend. The frontend displays this information in a readable format so that users can easily understand system performance.

## Project Structure
Cloud-Monitoring-System/
│── CloudMonitor/        (Java backend code)
│── index.html           (main frontend file)
│── style.css            (styling)
│── script.js            (logic for displaying data)
│── data.json            (sample data)

## Setup and Execution
To run this project on your system, follow these steps:

1. Download or clone the repository from GitHub.

2. Open the backend (CloudMonitor folder) in IntelliJ IDEA and run the Java application.

3. Open the `index.html` file in any web browser to view the frontend.

4. If you want to see real-time data, configure your AWS credentials. Otherwise, the project will still work using sample data.

## Note
AWS credentials are not included in this repository for security reasons.

## Future Improvements
- Improve the user interface  
- Add authentication and user login  
- Deploy the project online  
- Add alerts for high CPU or memory usage  

## Author
Ishita Goel
