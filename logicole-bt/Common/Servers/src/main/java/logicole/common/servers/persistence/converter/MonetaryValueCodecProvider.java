package logicole.common.servers.persistence.converter;

import logicole.common.datamodels.MonetaryValue;
import org.bson.codecs.Codec;
import org.bson.codecs.configuration.CodecProvider;
import org.bson.codecs.configuration.CodecRegistry;


public class MonetaryValueCodecProvider implements CodecProvider {

    protected MonetaryValueCodec monetaryValueCodec = new MonetaryValueCodec();

    @SuppressWarnings("unchecked")
    @Override
    public <T> Codec<T> get(Class<T> clazz, CodecRegistry codecRegistry) {
        
        if (clazz == MonetaryValue.class) {
            return (Codec<T>) monetaryValueCodec;
        }
        return null;
    }
}
