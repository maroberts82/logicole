package logicole.common.datamodels.ref;

import java.io.Serializable;

public class DataReferenceUpdate implements Serializable {
    
    private String refObjectName;
    private Boolean entityDeleted = false;
    private String object;

    public DataReferenceUpdate() {
    }

    public DataReferenceUpdate(String name, String object, Boolean isDeleted) {
        this.refObjectName = name;
        if (isDeleted != null && isDeleted) {
            this.entityDeleted = isDeleted;
        }
        this.object = object;
    }
    
    public void setRefObjectName(String name) {
        this.refObjectName = name;
    }  
    
    public String getRefObjectName() {
        return this.refObjectName;
    }
    
    public void setEntityDeleted(boolean isDeleted) {
        this.entityDeleted = isDeleted;
    }
    
    public Boolean getEntityDeleted() {
        return this.entityDeleted;
    }
    
    public String getObject() {return this.object;}
    public void setObject(String object)  {this.object = object;}

//    public static DataReferenceUpdate create(String collection, String t, Boolean isDeleted) {
//        return new DataReferenceUpdate(collection, t, isDeleted);
//    }
    
}
