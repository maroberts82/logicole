package logicole.common.general.immutability;

public interface IImmutable<T, B extends IMutableBuilder> {
    B getBuilder();
}
