<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Error Page</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 0;
            padding: 0;
            background-color: #f4f4f4;
            color: #333;
        }
        .container {
            max-width: 800px;
            margin: 50px auto;
            padding: 20px;
            background: #fff;
            box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
            border-radius: 5px;
        }
        h1 {
            color: #d9534f;
        }
        p {
            line-height: 1.6;
        }
        .error-details {
            margin-top: 20px;
            padding: 10px;
            background: #f9f9f9;
            border-left: 4px solid #d9534f;
            word-break: break-word;
        }
        a {
            color: #337ab7;
            text-decoration: none;
        }
        a:hover {
            text-decoration: underline;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>오류 발생</h1>
        <p>죄송합니다. 요청을 처리하는 중 문제가 발생했습니다.</p>

        <div class="error-details">
            <p><strong>에러 메시지:</strong> ${javax.servlet.error.message}</p>
            <p><strong>상태 코드:</strong> ${javax.servlet.error.status_code}</p>
            <p><strong>요청 URI:</strong> ${javax.servlet.error.request_uri}</p>
            <p><strong>예외 유형:</strong> ${javax.servlet.error.exception_type}</p>
        </div>

        <p>
            <a href="/">홈으로 돌아가기</a>
        </p>
    </div>
</body>
</html>
