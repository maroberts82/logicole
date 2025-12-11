package logicole.common.datamodels.general;


import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import logicole.common.general.exception.ApplicationException;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

@JsonSerialize
public class TreeNode<T extends ITreeData> implements Iterable<TreeNode<T>> {

    public String id;
    public String name;
    public String ancestry;
    public boolean hasChildIds = false;
    public T data;
    @JsonBackReference
    public TreeNode<T> parent;
    @JsonManagedReference
    public List<TreeNode<T>> children;

    public TreeNode() {

    }


    public TreeNode(T data, TreeNode<T> parent, boolean liveChildren) {
        this.data = data;
        this.name = data.getName();
        this.ancestry = data.getAncestry();
        this.parent = parent;
        this.children = liveChildren ? new ArrayList<>() : null;
        this.hasChildIds = !data.getChildIds().isEmpty();
        this.id = data.getId().toString();
    }

    public void setRootNode(T data) {
        this.id = data.getId().toString();
        this.name = data.getName();
        this.ancestry = data.getAncestry();
        this.data = data;
        this.hasChildIds = !data.getChildIds().isEmpty();
        this.children = new ArrayList<>();
    }



    public void addChild(TreeNode<T> child, String parentId) {
        if (child.data.getParentId().toString().equals(parentId)) {
            child.id = child.data.getId().toString();
            child.name = child.data.getName();
            child.hasChildIds = !child.data.getChildIds().isEmpty();
            if (!Objects.isNull(this.children)) {
                this.children.add(child);
            }
        } else {
            throw new ApplicationException("child nodes must have a parentId");
        }
    }

    public void addChildren(List<TreeNode<T>> children, String parentId) {
        children.forEach(child  -> this.addChild(child, parentId));

    }


    @Override
    public Iterator<TreeNode<T>> iterator() {
        return children.iterator();
    }

}
