package logicole.common.general.util;

import logicole.common.general.exception.FatalProcessingException;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.context.spi.CreationalContext;
import javax.enterprise.inject.spi.Bean;
import javax.enterprise.inject.spi.BeanManager;
import javax.enterprise.inject.spi.CDI;
import javax.inject.Inject;
import java.util.Iterator;
import java.util.Set;

@ApplicationScoped
public class CdiUtil {

    @Inject
    private BeanManager beanManager;

    public <T> T getNamedClass(String name, Class<T> clazz) {
        return getNamed(name, clazz, beanManager);
    }

    public static <T> T getNamed(String name, Class<T> clazz) {
        BeanManager staticBeanManager = CDI.current().getBeanManager();
        return getNamed(name, clazz, staticBeanManager);
    }
    public static <T> T getNamed(String name, Class<T> clazz, BeanManager beanManager) {

        Set<Bean<?>> beans = beanManager.getBeans(name);
        if (beans.size() == 0) {
            throw new FatalProcessingException("CDI bean not found - " + name);
        }
        Iterator<?> iterator = beans.iterator();
        Bean<T> bean = (Bean<T>) iterator.next();

        CreationalContext<T> ctx = beanManager.createCreationalContext(bean);
        T expectedBean = (T) beanManager.getReference(bean, Object.class, ctx);

        return expectedBean;
    }
}
