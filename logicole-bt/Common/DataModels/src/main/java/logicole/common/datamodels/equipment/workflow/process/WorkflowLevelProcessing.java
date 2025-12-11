package logicole.common.datamodels.equipment.workflow.process;


import logicole.common.datamodels.equipment.request.Comment;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;


public class WorkflowLevelProcessing {

    public OrganizationRef nodeRef;
    public OrganizationTypeRef nodeTypeRef;
    public Boolean autoApproveAfterReviews;
    public Integer levelId;
    public String levelName;
    public String status;
    public List<Comment> comments = new ArrayList<>();
    public List<Review> reviews = new ArrayList<>();
    public String updatedBy;
    @LcJsonFormatDate
    public Date updatedDate;


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkflowLevelProcessing)) return false;
        WorkflowLevelProcessing that = (WorkflowLevelProcessing) o;
        return Objects.equals(autoApproveAfterReviews, that.autoApproveAfterReviews) &&
                Objects.equals(levelId, that.levelId) &&
                Objects.equals(levelName, that.levelName) &&
                Objects.equals(status, that.status) &&
                Objects.equals(reviews, that.reviews) &&
                Objects.equals(updatedBy, that.updatedBy) &&
                Objects.equals(updatedDate, that.updatedDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(levelId, levelName, status, reviews, autoApproveAfterReviews, updatedBy, updatedDate);
    }
}
