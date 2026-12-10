ADMISSION INQUIRY MANAGEMENT SYSTEM - FRONTEND

Files:
- index.html : all page structure and forms
- style.css  : responsive styling
- script.js  : navigation, demo login, dashboards and UI actions

RUN IN BROWSER
1. Extract this ZIP.
2. Open index.html in Chrome or Edge.
3. Admin login (after running AdminPasswordSetup.java once):
   Username: piyush_admin
   Password: Piyush@123
4. Student: choose Create an account on the login page, register, then sign in.

IMPORTANT
This is a frontend browser demo. Demo records are stored in the browser's localStorage.
It is not connected to the Java/MySQL database yet. To make it a real multi-user application,
connect the Java backend through HTTP API endpoints and replace demo localStorage operations
with fetch() calls. Do not use demo credentials in production.

JAVA PROJECT PLACEMENT
For the existing Maven project, place these three files in:
src/main/web/
