package logicole.common.general.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.json.simple.JSONObject;


import javax.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@ApplicationScoped
public class JSONUtil {

    public <T> T tryDeserialize(String json, Class<T> clazz) {
        T val = null;
        if (json != null) {
            ObjectMapper mapper = new ObjectMapper();
            try {
                val = mapper.readValue(json, clazz);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return val;
    }

    public <T> T deserialize(String json, Class<T> clazz) throws IOException {
        DeserializationFeature feature = null;
        return deserialize(json, clazz, feature);
    }

    public <T> T deserialize(String json, Class<T> clazz, DeserializationFeature feature) throws IOException {
        T val = null;
        if (json != null) {
            ObjectMapper mapper = getStandardObjectMapper();
            if (feature != null) {
                mapper.enable(feature);
            }
            val = mapper.readValue(json, clazz);
        }
        return val;
    }

    public <T,U> T deserialize(String json, Class<T> clazz, Class<U> parameterClazz) throws IOException {
        DeserializationFeature feature = null;
        return deserialize(json, clazz, parameterClazz, feature);
    }

    public <T,U> T deserialize(String json, Class<T> clazz, Class<U> parameterClazz, DeserializationFeature feature) throws IOException {
        T val = null;
        if (json != null) {
            ObjectMapper mapper = getStandardObjectMapper();
            if (feature != null) {
                mapper.enable(feature);
            }
            JavaType type = mapper.getTypeFactory().constructParametricType(clazz, parameterClazz);
            val = mapper.readValue(json, type);
        }
        return val;
    }

    public String serialize(Object object, String defaultValue){
        try{
            return serialize(object);
        }catch(IOException e){
            return defaultValue;
        }
    }

    public String serialize(Object object) throws IOException {
        ObjectMapper mapper = getStandardObjectMapper();
        return mapper.writeValueAsString(object);
    }

    public String trySerialize(Object object){
        try{
            return serialize(object);
        }catch(IOException ioe){
            throw new RuntimeException(ioe);
        }
    }

    public String serializeWithBeautify(Object object) throws IOException {
        ObjectMapper mapper = getStandardObjectMapper();
        mapper.configure(SerializationFeature.INDENT_OUTPUT, true);
        return mapper.writeValueAsString(object);
    }

    public String serializeIgnoreNull(Object object) throws IOException {
        ObjectMapper mapper = getStandardObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        return mapper.writeValueAsString(object);
    }

    public String toJSONString(Map<String, Object> payloadMap) {
        return JSONObject.toJSONString(payloadMap);
    }

    public <T> List<T> deserializeList(String json, Class<T[]> aClass) throws IOException {
        T[] array = deserialize(json, aClass);
        return Arrays.asList(array);
    }

    public List<String> splitJson(final Byte[] jsonByteArray) throws IOException {
        byte[] bytes = new byte[jsonByteArray.length];
        int i = 0;

        for (Byte b : jsonByteArray) {
            bytes[i++] = b;
        }

        return splitJson(bytes);
    }

    public List<String> splitJson(final byte[] jsonByteArray) throws IOException {
        final JsonNode jsonNode = new ObjectMapper().readTree(jsonByteArray);
        return StreamSupport.stream(jsonNode.spliterator(), false)
                .map(JsonNode::toString)
                .collect(Collectors.toList());
    }

    public <T> void moveDataToObject(String[] tokens, T t, String[] fields, Class<T> tClass) throws NoSuchFieldException, IllegalAccessException {
        moveDataToObject(tokens, t, fields, tClass, true);
    }

    public <T> void moveDataToObject(String[] tokens, T t, String[] fields, Class<T> tClass, boolean doChecks) throws NoSuchFieldException, IllegalAccessException {
        if (!doChecks || tokens.length == fields.length) {
            for (int i = 0; i < fields.length; i++) {
                String val = tokens[i];
                String property = fields[i];
                Field field = tClass.getDeclaredField(property);
                field.set(t, val);
            }
        }
    }

    private ObjectMapper getStandardObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
        return mapper;
    }
}
