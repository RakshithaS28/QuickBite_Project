package com.quickbite.auth.controller;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class GlobalExceptionHandler { @ExceptionHandler(Exception.class) public Map<String,String> handle(Exception e){return Map.of("error",e.getMessage()==null?"Request failed":e.getMessage());} }
