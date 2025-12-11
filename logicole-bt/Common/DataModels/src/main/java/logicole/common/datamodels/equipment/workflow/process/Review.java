package logicole.common.datamodels.equipment.workflow.process;

import logicole.common.datamodels.equipment.request.Comment;

import java.util.ArrayList;
import java.util.List;

public class Review {
    public String roleId;
    public String reviewDisplayName;
    public String reviewStatus;
    public String elementName;
    public ReviewResult reviewResult;
    public String selectedUserId;
    public List<ReviewUser> reviewUsers = new ArrayList<>();
    public List<Comment> comments = new ArrayList<>();
}