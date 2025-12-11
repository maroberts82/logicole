package logicole.common.general.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.JacksonXmlModule;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.module.jaxb.JaxbAnnotationModule;

import java.io.IOException;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class XmlUtil {

    private XmlMapper getXmlMapper(boolean useSerializationIndentOutputFeature) {
        JacksonXmlModule module = new JacksonXmlModule();
        module.setDefaultUseWrapper(false);
        XmlMapper xmlMapper = new XmlMapper(module);

        xmlMapper.registerModule(new JaxbAnnotationModule());

        xmlMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        if (useSerializationIndentOutputFeature) {
            xmlMapper.enable(SerializationFeature.INDENT_OUTPUT);
        }

        return xmlMapper;
    }
    public <T> T deserialize(String xml, Class<T> clazz, boolean useSerializationIndentOutputFeature) throws IOException {
        T val = null;
        if (xml != null) {
            XmlMapper mapper = getXmlMapper(useSerializationIndentOutputFeature);
            val = mapper.readValue(xml, clazz);
        }

        return val;
    }

    public String serialize(Object object, boolean useSerializationIndentOutputFeature) throws IOException {
        XmlMapper mapper = getXmlMapper(useSerializationIndentOutputFeature);
        return mapper.writeValueAsString(object);
    }

}
