import {DrawingSummary} from '../space/models/drawing-summary.model';
import {FloorPlanDiscrepancy} from '../space/models/floor-plan-discrepancy.model';
import {Room} from '../space/models/space.model';
import {BulkUpdateResults} from '../models/bulk-update-results';

export class DrawingServiceMock {

  public selectedDrawingSummaries: Array<DrawingSummary> = [];
  public selectedDrawingSummary: DrawingSummary = null;

  public selectedFloorPlanDiscrepancy: FloorPlanDiscrepancy = null;
  public selectedDiscrepancyRooms: Array<Room> = [];
  public selectedRoomsToAdd: Array<Room> = [];
  public roomBulkUpdateResults: BulkUpdateResults = null;

  constructor() {
  }
}
