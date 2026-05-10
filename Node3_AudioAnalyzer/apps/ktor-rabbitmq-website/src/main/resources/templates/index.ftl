<#-- @ftlvariable name="entries" type="kotlin.collections.List<com.ktor.rabbitmq.website.BufferMessage>" -->
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Kotlin Journal</title>
</head>
<body style="text-align: center; font-family: sans-serif">
<img src="/static/ktor.png">
<h1>Kotlin Ktor Journal </h1>
<p><i>Powered by Ktor, kotlinx.html & Freemarker!</i></p>
<hr>
<#list entries as item>
    <div>
        <p>${item.bufferBody}</p>
    </div>
</#list>
<hr>
<div>
    <h3>Add a new journal entry!</h3>
    <form action="/start" method="post">
        <textarea name="bufferBody"></textarea>
        <br>
        <input type="submit">
    </form>
</div>
</body>
</html>
