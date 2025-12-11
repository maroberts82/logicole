package logicole.common.datamodels.asset.lookup;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class AuthoritativeSpaceEquipmentCriteriaRef extends ReferenceObject {
    public String jsn;
    public String contentName;
    public String roomCode;
    public String roomName;

    public AuthoritativeSpaceEquipmentCriteriaRef(){}

    public AuthoritativeSpaceEquipmentCriteriaRef(String id, String jsn, String contentName, String roomCode, String roomName) {
        this.id = id;
        this.jsn = jsn;
        this.contentName = contentName;
        this.roomCode = roomCode;
        this.roomName = roomName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        AuthoritativeSpaceEquipmentCriteriaRef that = (AuthoritativeSpaceEquipmentCriteriaRef) o;
        return Objects.equals(jsn, that.jsn) && Objects.equals(contentName, that.contentName) && Objects.equals(roomCode, that.roomCode) && Objects.equals(roomName, that.roomName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), jsn, contentName, roomCode, roomName);
    }
}
