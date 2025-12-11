package logicole.servers.spacemanagement.business.conversion.models;

import java.util.ArrayList;
import java.util.List;


public class DxfVertexPair {
    public DxfVertex vertex1;
    public DxfVertex vertex2;

    public static List<DxfVertexPair> getVertexPairList(List<DxfVertex> vertexList) {
        ArrayList<DxfVertexPair> returnList = new ArrayList<>();
        for (int i = 0; i < vertexList.size(); i++) {
            DxfVertexPair pair = new DxfVertexPair();
            pair.vertex1 = vertexList.get(i);
            int nextIdx = i + 1;
            if ((i + 1) == vertexList.size()) {
                nextIdx = 0;
            }
            pair.vertex2 = vertexList.get(nextIdx);
            returnList.add(pair);
        }
        return returnList;
    }
}
