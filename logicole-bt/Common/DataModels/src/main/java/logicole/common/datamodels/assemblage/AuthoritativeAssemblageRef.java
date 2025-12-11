package logicole.common.datamodels.assemblage;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class AuthoritativeAssemblageRef extends ReferenceObject {
    public AuthoritativeAssemblageRef() {}
    public AuthoritativeAssemblageRef(String id) {
        this.id = id;
    }
}
