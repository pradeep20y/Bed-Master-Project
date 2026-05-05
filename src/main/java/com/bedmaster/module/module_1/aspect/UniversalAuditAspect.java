package com.bedmaster.module.module_1.aspect;
import com.bedmaster.module.module_1.annotation.AuditLog;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.bedmaster.module.module_1.annotation.AuditStateChange;
import com.bedmaster.module.module_1.dto.UserResponse;
import com.bedmaster.module.module_1.security.CustomUserDetails;
import com.bedmaster.module.module_1.service.AuditService;
import com.bedmaster.module.module_1.service.UserService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.CodeSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Aspect
@Component
public class UniversalAuditAspect {

    private final ObjectMapper objectMapper; // Jackson for JSON conversion
    private final AuditService auditService;
    private final UserService userService;

    public UniversalAuditAspect(ObjectMapper objectMapper, AuditService auditService, UserService userService) {
        this.objectMapper = objectMapper;
        this.auditService = auditService;
        this.userService = userService;
    }

    @AfterReturning(pointcut = "@annotation(auditAnnotation)", returning = "result")
    public void logAnyAction(JoinPoint joinPoint, AuditLog auditAnnotation, Object result) {
        try {

            Map<String, Object> currentUser = extractUserContext();

            // 1. Get Method Signature Details
            CodeSignature signature = (CodeSignature) joinPoint.getSignature();
            String methodName = signature.getName();
            String className = signature.getDeclaringType().getSimpleName();
            String resourceInfo = className + "#" + methodName;

            // 2. Map Parameter Names to their Values
            String[] parameterNames = signature.getParameterNames();
            Object[] args = joinPoint.getArgs();
            Map<String, Object> payload = new HashMap<>();

            for (int i = 0; i < args.length; i++) {
                String paramName = parameterNames[i];
                Object value = args[i];

                // SECURITY: Filter out sensitive fields
                payload.put(paramName, value);

            }

            // 3. Convert Payload and Result to JSON Strings
            String inputJson = objectMapper.writeValueAsString(payload);
            String outputJson = null;
            if (!"SIGN_IN".equals(auditAnnotation.action())) {
                outputJson = objectMapper.writeValueAsString(result);
            }

            // 4. Save to Database
            // Assuming your AuditLog entity has 'action', 'module', 'inputData', 'outputData'
            auditService.saveAuditLog(
                    Long.valueOf(currentUser.get("userId")+""),
                    auditAnnotation.action(),
                    resourceInfo,
                    inputJson,                     // The entire input payload as JSON
                    outputJson                     // The entire response as JSON
            );

        } catch (Exception e) {
            // Crucial: Audit logging should never crash the main business logic
            System.err.println("Audit failed: " + e.getMessage());
        }
    }


    @AfterThrowing(pointcut = "@annotation(auditAnnotation)", throwing = "ex")
    public void logFailedAction(JoinPoint joinPoint, AuditLog auditAnnotation, Exception ex) {
        try {
            Map<String, Object> currentUser = extractUserContext();

            CodeSignature signature = (CodeSignature) joinPoint.getSignature();
            String resourceInfo = signature.getDeclaringType().getSimpleName() + "#" + signature.getName();

            String[] parameterNames = signature.getParameterNames();
            Object[] args = joinPoint.getArgs();
            Map<String, Object> payload = new HashMap<>();
            for (int i = 0; i < args.length; i++) {
                payload.put(parameterNames[i], args[i]);
            }

            String inputJson = objectMapper.writeValueAsString(payload);
            String errorJson = objectMapper.writeValueAsString(
                    Map.of("error", ex.getClass().getSimpleName(), "message", ex.getMessage())
            );

            auditService.saveAuditLog(
                    Long.valueOf(currentUser.get("userId") + ""),
                    auditAnnotation.action() + "_FAILED",
                    resourceInfo,
                    inputJson,
                    errorJson
            );
        } catch (Exception e) {
            System.err.println("Audit (failure) logging failed: " + e.getMessage());
        }
    }

    @Around("@annotation(auditStateChange)")
    public Object auditAround(ProceedingJoinPoint joinPoint, AuditStateChange auditStateChange ) throws Throwable {
        // 1. Extract ID from method args

        CodeSignature signature = (CodeSignature) joinPoint.getSignature();
        String methodName = signature.getName();
        String className = signature.getDeclaringType().getSimpleName();
        String resourceInfo = className + "#" + methodName;

        Map<String, Object> currentUser = extractUserContext();
        String email = (String) joinPoint.getArgs()[0];

        // 2. Fetch BEFORE state via service
        UserResponse beforeState = userService.getUserByEmail(email);

        // 3. Proceed with business logic
        Object result = joinPoint.proceed();
//        Long userId, String action, String resource, String inp_meta,String out_meta
        // 4. Save audit log
        System.out.println(result);
        System.out.println("Hello");
        auditService.saveAuditLog(
                Long.valueOf(currentUser.get("userId")+""),
                auditStateChange.action(),
                resourceInfo,
                beforeState.toString(),
                result.toString()
                );

        // 5. Return result
        return result;
    }




    private Map<String, Object> extractUserContext() {
        String username = "SYSTEM/ANONYMOUS";
        Long userId = null;

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()) {
            Object principal = authentication.getPrincipal();
            if (principal instanceof CustomUserDetails customUserDetails) {
                username = customUserDetails.getUsername();
                userId = customUserDetails.getUserId();
            }
        }

        Map<String, Object> context = new HashMap<>();
        context.put("username", username);
        context.put("userId", userId);
        return context;
    }


}