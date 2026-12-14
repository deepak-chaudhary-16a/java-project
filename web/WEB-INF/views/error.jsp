<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<% Object code = request.getAttribute("jakarta.servlet.error.status_code"); %>
<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Java Intelligent Project</title><link rel="stylesheet" href="/static/style.css"></head>
<body><main class="narrow">
<h1><%= Integer.valueOf(404).equals(code) ? "Page not found" : Integer.valueOf(403).equals(code) ? "You cannot open this page" : "Something went wrong" %></h1>
<p><%= Integer.valueOf(403).equals(code) ? "Your account may not have access, or the page was open too long. Go to the start and try again." : "Go to the start and try again." %></p>
<p><a class="button" href="/home">Go to start</a></p>
</main></body></html>
