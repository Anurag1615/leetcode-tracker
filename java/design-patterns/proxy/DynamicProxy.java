import java.lang.reflect.*;
public class DynamicProxy {
  public interface Service { String read(); }
  public static void main(String[] args) {
    Service target = () -> "report";
    Service proxy = (Service) Proxy.newProxyInstance(
      Service.class.getClassLoader(), new Class<?>[]{Service.class},
      (obj, method, params) -> {
        System.out.println("Calling " + method.getName());
        try { return method.invoke(target, params); }
        catch (InvocationTargetException e) { throw e.getCause(); }
      });
    System.out.println(proxy.read());
  }
}