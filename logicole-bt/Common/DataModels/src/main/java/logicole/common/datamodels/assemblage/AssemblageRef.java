package logicole.common.datamodels.assemblage;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class AssemblageRef extends ReferenceObject {

    public String identifier;
    public String increment;
    public String instance;
    public String subAssemblage;
    public String buildControlNumber;
    public String description;
    public Integer externalReferenceNumber;
    public String capability;
    public String roleOfCare;
    public String assemblageType;
    public String packType;
    public Integer a1ManHours;
    public Integer a2ManHours;
    public Integer storageReq;
    public Integer noOfPallets;
    public Integer cube;
    public Integer weight;
    public String subAssemblageDescription;
    public AssociatedOrganizationRef associatedOrganizationRef;
    public OrganizationRef managedByNodeRef;
    public OrganizationRef customerNodeRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        AssemblageRef that = (AssemblageRef) o;
        return Objects.equals(identifier, that.identifier) && Objects.equals(increment, that.increment) && Objects.equals(instance, that.instance) && Objects.equals(subAssemblage, that.subAssemblage) && Objects.equals(buildControlNumber, that.buildControlNumber) && Objects.equals(description, that.description) && Objects.equals(externalReferenceNumber, that.externalReferenceNumber) && Objects.equals(capability, that.capability) && Objects.equals(roleOfCare, that.roleOfCare) && Objects.equals(assemblageType, that.assemblageType) && Objects.equals(packType, that.packType) && Objects.equals(a1ManHours, that.a1ManHours) && Objects.equals(a2ManHours, that.a2ManHours) && Objects.equals(storageReq, that.storageReq) && Objects.equals(noOfPallets, that.noOfPallets) && Objects.equals(cube, that.cube) && Objects.equals(weight, that.weight) && Objects.equals(subAssemblageDescription, that.subAssemblageDescription) && Objects.equals(associatedOrganizationRef, that.associatedOrganizationRef) && Objects.equals(managedByNodeRef, that.managedByNodeRef) && Objects.equals(customerNodeRef, that.customerNodeRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), identifier, increment, instance, subAssemblage, buildControlNumber, description, externalReferenceNumber, capability, roleOfCare, assemblageType, packType, a1ManHours, a2ManHours, storageReq, noOfPallets, cube, weight, subAssemblageDescription, associatedOrganizationRef, managedByNodeRef, customerNodeRef);
    }
}
