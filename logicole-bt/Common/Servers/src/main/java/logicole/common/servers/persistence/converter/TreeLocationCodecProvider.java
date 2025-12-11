package logicole.common.servers.persistence.converter;

import logicole.common.datamodels.general.tree.TreeLocation;
import org.bson.codecs.Codec;
import org.bson.codecs.configuration.CodecProvider;
import org.bson.codecs.configuration.CodecRegistry;

public class TreeLocationCodecProvider implements CodecProvider {
    @Override
    public <T> Codec<T> get(Class<T> aClass, CodecRegistry codecRegistry) {
        if (aClass == TreeLocation.class){
            return (Codec<T>) new TreeLocationCodec(codecRegistry);
        }

        return null;
    }
}
