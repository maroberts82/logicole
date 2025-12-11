package logicole.common.datamodels.user;

public class RoleWithOptions<T extends RoleWithOptions.Options> extends Role {

    public Class<T> clazz;

    public class Options {
    }

}
