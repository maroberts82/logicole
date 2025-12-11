package logicole.common.datamodels.assemblage;

import java.util.ArrayList;
import java.util.List;

public class MoveStageAuthoritativeAssemblageResponse {
    public List<String> idsThatWereMoved = new ArrayList<>();
    public List<String> idsThatWereNotMoved = new ArrayList<>();

    public MoveStageAuthoritativeAssemblageResponse() {
    }
}
