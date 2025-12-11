package logicole.common.servers.persistence.converter;

import logicole.common.datamodels.general.tree.TreeLocation;
import org.bson.BsonReader;
import org.bson.BsonWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;
import org.bson.codecs.configuration.CodecRegistry;

public class TreeLocationCodec implements Codec<TreeLocation> {
    private final CodecRegistry registry;
    private final Codec<TreeLocation.Builder> mutableCodec;

    public TreeLocationCodec(CodecRegistry registry) {
        this.registry = registry;
        this.mutableCodec = this.registry.get(TreeLocation.Builder.class);
    }

    @Override
    public TreeLocation decode(BsonReader bsonReader, DecoderContext decoderContext) {
        TreeLocation.Builder builder = mutableCodec.decode(bsonReader, decoderContext);
        TreeLocation build = builder.build();
        return build;
    }

    @Override
    public void encode(BsonWriter bsonWriter, TreeLocation treeLocation, EncoderContext encoderContext) {
        TreeLocation.Builder builder = treeLocation.getBuilder();
        mutableCodec.encode(bsonWriter, builder, encoderContext);
    }

    @Override
    public Class<TreeLocation> getEncoderClass() {
        return TreeLocation.class;
    }
}
