package cn.har01d.crm.aop;

import cn.har01d.crm.entity.AuditLog;
import cn.har01d.crm.service.AuditLogService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
public class AuditAspect {

    private final AuditLogService auditLogService;

    public AuditAspect(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.CustomerController.create(..))", returning = "result")
    public void logCustomerCreate(JoinPoint jp, Object result) {
        logCreate("customer", result);
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.CustomerController.update(..))", returning = "result")
    public void logCustomerUpdate(JoinPoint jp, Object result) {
        logUpdate("customer", jp, result);
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.CustomerController.delete(..))", returning = "result")
    public void logCustomerDelete(JoinPoint jp, Object result) {
        logDelete("customer", jp);
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.ContactController.create(..))", returning = "result")
    public void logContactCreate(JoinPoint jp, Object result) {
        logCreate("contact", result);
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.ContactController.update(..))", returning = "result")
    public void logContactUpdate(JoinPoint jp, Object result) {
        logUpdate("contact", jp, result);
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.ContactController.delete(..))", returning = "result")
    public void logContactDelete(JoinPoint jp, Object result) {
        logDelete("contact", jp);
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.DealController.create(..))", returning = "result")
    public void logDealCreate(JoinPoint jp, Object result) {
        logCreate("deal", result);
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.DealController.update(..))", returning = "result")
    public void logDealUpdate(JoinPoint jp, Object result) {
        logUpdate("deal", jp, result);
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.DealController.updateStage(..))", returning = "result")
    public void logDealStageChange(JoinPoint jp, Object result) {
        Object body = unwrap(result);
        Long id = getId(body);
        String name = getName(body);
        auditLogService.log(AuditLog.ActionType.STAGE_CHANGE, "deal", id, name, "Stage changed");
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.DealController.delete(..))", returning = "result")
    public void logDealDelete(JoinPoint jp, Object result) {
        logDelete("deal", jp);
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.ActivityController.create(..))", returning = "result")
    public void logActivityCreate(JoinPoint jp, Object result) {
        logCreate("activity", result);
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.ActivityController.update(..))", returning = "result")
    public void logActivityUpdate(JoinPoint jp, Object result) {
        logUpdate("activity", jp, result);
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.ActivityController.delete(..))", returning = "result")
    public void logActivityDelete(JoinPoint jp, Object result) {
        logDelete("activity", jp);
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.ProductController.create(..))", returning = "result")
    public void logProductCreate(JoinPoint jp, Object result) {
        logCreate("product", result);
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.ProductController.update(..))", returning = "result")
    public void logProductUpdate(JoinPoint jp, Object result) {
        logUpdate("product", jp, result);
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.ProductController.delete(..))", returning = "result")
    public void logProductDelete(JoinPoint jp, Object result) {
        logDelete("product", jp);
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.EmailController.sendEmail(..))", returning = "result")
    public void logSendEmail(JoinPoint jp, Object result) {
        auditLogService.log(AuditLog.ActionType.SEND_EMAIL, "email", null, null, "Email sent");
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.EmailController.sendWithTemplate(..))", returning = "result")
    public void logSendWithTemplate(JoinPoint jp, Object result) {
        auditLogService.log(AuditLog.ActionType.SEND_EMAIL, "email", null, null, "Email sent with template");
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.ImportExportController.exportCsv(..))", returning = "result")
    public void logExportCsv(JoinPoint jp, Object result) {
        String entity = (String) jp.getArgs()[0];
        auditLogService.log(AuditLog.ActionType.EXPORT, entity, null, null, "Exported CSV");
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.ImportExportController.exportExcel(..))", returning = "result")
    public void logExportExcel(JoinPoint jp, Object result) {
        String entity = (String) jp.getArgs()[0];
        auditLogService.log(AuditLog.ActionType.EXPORT, entity, null, null, "Exported Excel");
    }

    @AfterReturning(pointcut = "execution(* cn.har01d.crm.controller.ImportExportController.importData(..))", returning = "result")
    public void logImport(JoinPoint jp, Object result) {
        String entity = (String) jp.getArgs()[0];
        auditLogService.log(AuditLog.ActionType.IMPORT, entity, null, null, "Data imported");
    }

    private void logCreate(String entityType, Object result) {
        Object body = unwrap(result);
        Long id = getId(body);
        String name = getName(body);
        auditLogService.log(AuditLog.ActionType.CREATE, entityType, id, name);
    }

    private void logUpdate(String entityType, JoinPoint jp, Object result) {
        Object body = unwrap(result);
        Long id = getId(body);
        if (id == null && jp.getArgs().length > 0 && jp.getArgs()[0] instanceof Long argId) {
            id = argId;
        }
        String name = getName(body);
        auditLogService.log(AuditLog.ActionType.UPDATE, entityType, id, name);
    }

    private void logDelete(String entityType, JoinPoint jp) {
        Long id = null;
        if (jp.getArgs().length > 0 && jp.getArgs()[0] instanceof Long argId) {
            id = argId;
        }
        auditLogService.log(AuditLog.ActionType.DELETE, entityType, id, null);
    }

    private Object unwrap(Object obj) {
        if (obj instanceof ResponseEntity<?> re) return re.getBody();
        return obj;
    }

    private Long getId(Object obj) {
        if (obj == null) return null;
        try {
            Method m = obj.getClass().getMethod("id");
            Object val = m.invoke(obj);
            if (val instanceof Long l) return l;
        } catch (Exception ignored) {}
        try {
            Method m = obj.getClass().getMethod("getId");
            Object val = m.invoke(obj);
            if (val instanceof Long l) return l;
        } catch (Exception ignored) {}
        return null;
    }

    private String getName(Object obj) {
        if (obj == null) return null;
        for (String methodName : new String[]{"name", "getName", "title", "getTitle", "subject", "getSubject"}) {
            try {
                Method m = obj.getClass().getMethod(methodName);
                Object val = m.invoke(obj);
                if (val instanceof String s) return s;
            } catch (Exception ignored) {}
        }
        return null;
    }
}
