package logicole.servers.spacemanagement.business.conversion.models;

import logicole.servers.spacemanagement.business.conversion.models.entities.DxfViewport;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfLayout;
import logicole.servers.spacemanagement.business.conversion.models.tables.DxfBlockRecord;

public class DxfSpaceInformation {
    public DxfBlockRecord modelSpaceBlockRecord;
    public DxfBlockRecord paperSpaceBlockRecord;
    public DxfLayout modelSpaceLayout;
    public DxfLayout paperSpaceLayout;
    public DxfViewport paperSpaceViewport;
}
