package com.example.taskmanagement.exception;

public class UserHasTasksException extends  RuntimeException{

    public UserHasTasksException(String message)
    {
        super(message);
    }
}
