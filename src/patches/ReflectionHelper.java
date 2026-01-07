package patches;

import java.lang.reflect.Method;

public class ReflectionHelper {

    @SuppressWarnings("unchecked")
    public static <T> T invokePrivate(Object obj, String methodName, Object... args) {
        Class<?> cls = obj.getClass();

        while (cls != null) { // 遍历父类
            for (Method method : cls.getDeclaredMethods()) {
                if (!method.getName().equals(methodName)) continue;
                if (method.getParameterCount() != args.length) continue;

                // 找到匹配的方法，尝试调用
                try {
                    method.setAccessible(true);
                    return (T) method.invoke(obj, args);
                } catch (Exception e) {
                    throw new RuntimeException("invokePrivate 调用失败: " + methodName, e);
                }
            }
            cls = cls.getSuperclass();
        }

        throw new RuntimeException("invokePrivate 找不到方法: " + methodName);
    }
}
