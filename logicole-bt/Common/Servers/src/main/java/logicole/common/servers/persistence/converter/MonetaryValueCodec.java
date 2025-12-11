/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package logicole.common.servers.persistence.converter;

import logicole.common.datamodels.MonetaryValue;
import org.bson.*;
import org.bson.codecs.*;
import org.bson.types.Decimal128;

import java.math.BigDecimal;

public class MonetaryValueCodec implements Codec<MonetaryValue> {

    @Override
    public Class<MonetaryValue> getEncoderClass() {
        return MonetaryValue.class;
    }

    @Override
    public void encode(final BsonWriter writer, final MonetaryValue value, final EncoderContext encoderContext) {
        BigDecimal bigDecimal = value.getBigDecimalVal();
        if (bigDecimal != null) {
            Decimal128 decimal128 = new Decimal128(bigDecimal);
            writer.writeDecimal128(decimal128);
        }
    }

    @Override
    public MonetaryValue decode(final BsonReader reader, final DecoderContext decoderContext) {

        MonetaryValue retval = null;
        if (BsonType.DECIMAL128.equals(reader.getCurrentBsonType())) {
            Decimal128 decimal128 = reader.readDecimal128();
            BigDecimal bigDecimal = decimal128.bigDecimalValue();
            retval = new MonetaryValue(bigDecimal);
        } else if (BsonType.DOUBLE.equals(reader.getCurrentBsonType())) {
            Double dbl = reader.readDouble();
            retval = new MonetaryValue(dbl);
        } else if (BsonType.INT32.equals(reader.getCurrentBsonType())) {
            Integer dbl = reader.readInt32();
            retval = new MonetaryValue(dbl);
        } else if (BsonType.INT64.equals(reader.getCurrentBsonType())) {
            Long dbl = reader.readInt64();
            retval = new MonetaryValue(dbl);
        } else if (BsonType.STRING.equals(reader.getCurrentBsonType())) {
            String val = reader.readString();
            retval = new MonetaryValue(val);
        }

        return retval;
    }

}
