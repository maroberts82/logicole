package logicole.common.datamodels.general.tree;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import logicole.common.general.immutability.IImmutable;
import logicole.common.general.immutability.IMutableBuilder;
import logicole.common.general.immutability.ImmutableArrayList;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonDeserialize(builder = TreeLocation.Builder.class)
public class TreeLocation implements IImmutable<TreeLocation, TreeLocation.Builder> {
    private final String ancestry;
    private final String parentId;
    private final ImmutableArrayList<String> childIds;

    public TreeLocation(String parentId, String ancestry, List<String> childIds) {
        this.parentId = parentId;
        this.ancestry = ancestry;
        this.childIds = new ImmutableArrayList<>(childIds);
    }

    public TreeLocation(String parentId, String ancestry, ImmutableArrayList<String> childIds) {
        this.parentId = parentId;
        this.ancestry = ancestry;
        this.childIds = new ImmutableArrayList<>(childIds);
    }

    public TreeLocation(TreeLocation orig) {
        this(orig.parentId, orig.ancestry, orig.childIds);
    }

    @BsonIgnore
    public String getAncestry() {
        return ancestry;
    }

    @BsonIgnore
    public String getParentId() {
        return parentId;
    }

    @BsonIgnore
    @JsonIgnore
    public ImmutableArrayList<String> getChildIds() {
        return childIds;
    }

    @BsonIgnore
    @JsonProperty("childIds")
    public List<String> getChildIdList() {
        return childIds.asList();
    }

    @Override
    @BsonIgnore
    @JsonIgnore
    public TreeLocation.Builder getBuilder() {
        TreeLocation.Builder builder = new TreeLocation.Builder();
        builder.parentId = parentId;
        builder.ancestry = ancestry;
        builder.childIds = childIds.asList();
        return builder;
    }


    @JsonPOJOBuilder
    public static class Builder implements IMutableBuilder<TreeLocation> {
        public String ancestry;
        public String parentId;
        public List<String> childIds = new ArrayList<>();

        public TreeLocation build() {
            TreeLocation treeLocation = new TreeLocation(parentId, ancestry, childIds);
            return treeLocation;
        }
    }

}
