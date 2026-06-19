package org.lj.tails.aspect;
import org.lj.tails.pojo.Result;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.lj.tails.pojo.OperateLog;
import org.lj.tails.mapper.OperateLogMapper;
import org.lj.tails.utils.CurrentHolder;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.stream.Collectors;



@Aspect
@Component
public class OperateLogAspect {

    private final OperateLogMapper operateLogMapper;

    public OperateLogAspect(OperateLogMapper operateLogMapper) {
        this.operateLogMapper = operateLogMapper;
    }

    // 切点：匹配标注了 @org.lj.tails.anno.OperateLog 注解的方法
    @Pointcut("@annotation(org.lj.tails.anno.OperateLog)")
    public void logPointcut() {
    }

    @Around("logPointcut()")
    public Object logOperate(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 获取操作人ID（必须根据实际认证机制实现）
        Integer operateEmpId = getOperateEmpId();

        // 获取方法信息
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = joinPoint.getSignature().getName();

        // 获取方法参数（优化：避免直接toString导致的长字符串）
        String methodParams = formatMethodParams(joinPoint.getArgs());

        // 执行目标方法
        Object result = null;
        try {
            result = joinPoint.proceed();
        } catch (Exception e) {
            // 记录异常，但不中断主业务
            throw e;
        }

        long endTime = System.currentTimeMillis();
        long costTime = endTime - startTime;

        // 获取操作人姓名
        String operateEmpName = getOperateEmpName();

        // 构建日志对象
        OperateLog operateLog = new OperateLog();
        operateLog.setOperateEmpId(operateEmpId);
        operateLog.setOperateTime(LocalDateTime.now());
        operateLog.setClassName(className);
        operateLog.setMethodName(methodName);
        operateLog.setMethodParams(methodParams);
        // 格式化返回值，只显示关键信息
        String returnValue = "null";
        if (result != null) {
            if (result instanceof Result) {
                Result resultObj = (Result) result;  // 移除泛型参数
                returnValue = "{\"code\":" + resultObj.getCode() + ",\"msg\":\"" + resultObj.getMsg() + "\"}";
            } else {
                returnValue = result.toString();
            }
        }
        // 限制返回值长度，避免数据库字段长度超出
        if (returnValue.length() > 500) {
            returnValue = returnValue.substring(0, 500) + "...";
        }
        operateLog.setReturnValue(returnValue);
        operateLog.setCostTime(costTime);
        operateLog.setOperateEmpName(operateEmpName);

        // 保存日志（使用异步方式避免阻塞主业务）
        saveLogAsync(operateLog);

        // 返回结果
        return result;
    }

    /**
     * 格式化方法参数（避免长字符串和敏感信息）
     * @param args 方法参数
     * @return 格式化后的参数字符串
     */
    private String formatMethodParams(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }

        return Arrays.stream(args)
                .map(arg -> {
                    if (arg instanceof String) {
                        // 对字符串参数进行脱敏处理（示例：手机号、身份证号）
                        return arg.toString().replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
                    }
                    return arg != null ? arg.toString() : "null";
                })
                .collect(Collectors.joining(", ", "[", "]"));
    }

    /**
     * 获取操作人ID（必须根据您的认证机制实现）
     * 请替换为实际实现
     */
    private Integer getOperateEmpId() {
        // 从CurrentHolder获取当前用户ID
        Integer currentId = CurrentHolder.getCurrentId();
        if (currentId != null) {
            return currentId;
        }
        return 1; // 默认返回值
    }

    private String getOperateEmpName() {
        // 优先从CurrentHolder获取当前用户名
        String currentName = CurrentHolder.getCurrentName();
        if (currentName != null) {
            return currentName;
        }

        // 备选方案：如果姓名不存在但有ID，则显示ID
        Integer currentId = CurrentHolder.getCurrentId();
        if (currentId != null) {
            return "用户ID:" + currentId;
        }
        return "未知用户";
    }

    /**
     * 异步保存日志（避免阻塞主业务）
     * @param operateLog 操作日志
     */
    private void saveLogAsync(OperateLog operateLog) {
        // 实际项目中可以使用线程池异步保存
        // 这里简化实现，实际项目建议使用线程池
        new Thread(() -> {
            try {
                operateLogMapper.insert(operateLog);
            } catch (Exception e) {
                // 日志记录失败处理（可记录到错误日志）
                System.err.println("操作日志保存失败: " + e.getMessage());
            }
        }).start();
    }
}