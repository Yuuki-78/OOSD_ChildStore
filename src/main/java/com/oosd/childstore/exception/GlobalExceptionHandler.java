package com.oosd.childstore.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

/**
 * Chuyển các ngoại lệ nghiệp vụ và hệ thống thành trang lỗi tiếng Việt nhất quán.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleNotFound(ResourceNotFoundException exception,
                                       HttpServletRequest request) {
        log.warn("Tài nguyên không tìm thấy: {}", exception.getMessage());
        return errorView(HttpStatus.NOT_FOUND, "404",
                "Không tìm thấy dữ liệu được yêu cầu.",
                request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDenied(AccessDeniedException exception,
                                           HttpServletRequest request) {
        log.warn("Từ chối truy cập tới {}", request.getRequestURI());
        return errorView(HttpStatus.FORBIDDEN, "403",
                "Bạn không có quyền truy cập chức năng này.",
                request);
    }

    @ExceptionHandler({
            InsufficientStockException.class,
            ProductDiscontinuedException.class
    })
    public ModelAndView handleConflict(RuntimeException exception,
                                       HttpServletRequest request) {
        log.warn("Xung đột nghiệp vụ: {}", exception.getMessage());
        return errorView(HttpStatus.CONFLICT, "409",
                exception.getMessage(),
                request);
    }

    @ExceptionHandler({
            BusinessRuleException.class,
            MethodArgumentNotValidException.class,
            BindException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ModelAndView handleBadRequest(Exception exception,
                                         HttpServletRequest request) {
        String message = exception.getMessage();
        if (exception instanceof BusinessRuleException) {
            message = exception.getMessage();
        } else if (exception instanceof MethodArgumentTypeMismatchException mismatch
                && "quantity".equals(mismatch.getName())) {
            message = "Số lượng phải là số nguyên dương.";
        } else {
            message = "Dữ liệu gửi lên không hợp lệ.";
        }
        log.warn("Yêu cầu không hợp lệ: {}", message);
        return errorView(HttpStatus.BAD_REQUEST, "400",
                message,
                request);
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleUnexpected(Exception exception,
                                         HttpServletRequest request) {
        log.error("Lỗi hệ thống tại {}", request.getRequestURI(), exception);
        return errorView(HttpStatus.INTERNAL_SERVER_ERROR, "500",
                "Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau.",
                request);
    }

    private ModelAndView errorView(HttpStatus status,
                                   String templateName,
                                   String message,
                                   HttpServletRequest request) {
        ModelAndView modelAndView = new ModelAndView("error/" + templateName);
        modelAndView.setStatus(status);
        modelAndView.addObject("errorMessage", message);
        modelAndView.addObject("requestUri", request.getRequestURI());
        modelAndView.addObject("statusCode", status.value());
        return modelAndView;
    }
}
