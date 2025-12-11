package logicole.common.general.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.modelmapper.spi.MatchingStrategy;

import javax.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

@ApplicationScoped
public class ObjectMapper {

    public <T, U> List<T> getList(Class<T[]> clazz, Collection<U> uList) {
        ModelMapper mapper = getMapper();
        T[] tArray = mapper.map(uList, clazz);
        return Arrays.asList(tArray);
    }

    public <T, U> List<T> getList(Class<T[]> clazz, Collection<U> uList, MatchingStrategy strategy) {
        ModelMapper mapper = getMapper();
        mapper.getConfiguration().setMatchingStrategy(strategy);
        T[] tArray = mapper.map(uList, clazz);
        return Arrays.asList(tArray);
    }

    public <T, U> List<T> getList(Class<T[]> clazz, List<U> uList) {
        ModelMapper mapper = getMapper();
        T[] tArray = mapper.map(uList, clazz);
        return Arrays.asList(tArray);
    }

    public <T, U> List<T> getList(Class<T[]> clazz, List<U> uList, MatchingStrategy strategy) {
        ModelMapper mapper = getMapper();
        mapper.getConfiguration().setMatchingStrategy(strategy);
        T[] tArray = mapper.map(uList, clazz);
        return Arrays.asList(tArray);
    }

    public <T, U> List<T> getList(Class<T[]> clazz, List<U> uList, PropertyMap<?, ?> pmap) {
        ModelMapper mapper = getMapper();
        if (pmap != null) {
            mapper.addMappings(pmap);
        }
        T[] tArray = mapper.map(uList, clazz);
        return Arrays.asList(tArray);
    }

    public <T, U> List<T> getList(Class<T[]> clazz, List<U> uList, PropertyMap<?, ?> pmap, MatchingStrategy strategy) {
        ModelMapper mapper = getMapper();
        if (pmap != null) {
            mapper.addMappings(pmap);
        }
        mapper.getConfiguration().setMatchingStrategy(strategy);
        T[] tArray = mapper.map(uList, clazz);
        return Arrays.asList(tArray);
    }


    public <T, U> T getObject(Class<T> clazz, U uObject) {

        T returnObject = null;

        if (uObject != null) {
            ModelMapper mapper = getMapper();
            returnObject = mapper.map(uObject, clazz);
        }

        return returnObject;
    }

    public <T, U> T getObject(Class<T> clazz, U uObject, MatchingStrategy strategy) {

        T returnObject = null;

        if (uObject != null) {
            ModelMapper mapper = getMapper();
            mapper.getConfiguration().setMatchingStrategy(strategy);
            returnObject = mapper.map(uObject, clazz);
        }

        return returnObject;
    }

    public <T, U> T getObject(Class<T> clazz, U uObject, PropertyMap<?, ?> pmap) {

        T returnObject = null;

        if (uObject != null) {
            ModelMapper mapper = getMapper();
            if (pmap != null) {
                mapper.addMappings(pmap);
            }

            returnObject = mapper.map(uObject, clazz);
        }
        return returnObject;
    }

    public <T, U> T getObject(Class<T> clazz, U uObject, Converter<?, ?> converter) {

        T returnObject = null;

        if (uObject != null) {
            ModelMapper mapper = getMapper();
            if (converter != null) {
                mapper.addConverter(converter);
            }

            returnObject = mapper.map(uObject, clazz);
        }
        return returnObject;
    }

    public <T, U> T getObject(Class<T> clazz, U uObject, Converter<?, ?> converter, PropertyMap<?, ?> pmap) {

        T returnObject = null;

        if (uObject != null) {
            ModelMapper mapper = getMapper();
            if (converter != null) {
                mapper.addConverter(converter);
            }
            if (pmap != null) {
                mapper.addMappings(pmap);
            }

            returnObject = mapper.map(uObject, clazz);
        }
        return returnObject;
    }

    public ModelMapper getMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration().setFieldMatchingEnabled(true);
        return mapper;
    }

    public <T> T stringToJson(Class<T> clazz, String jsonStr) {
        T obj;
        com.fasterxml.jackson.databind.ObjectMapper jmapper = new com.fasterxml.jackson.databind.ObjectMapper();
        jmapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        try {
            obj = jmapper.readValue(jsonStr, clazz);
        } catch (IOException e) {
            throw new RuntimeException("could not convert json string to object.", e);
        }
        return obj;
    }


}
