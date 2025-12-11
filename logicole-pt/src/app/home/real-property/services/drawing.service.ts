import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {DrawingSummary} from '../space/models/drawing-summary.model';
import {Room} from '../space/models/space.model';
import {BehaviorSubject} from 'rxjs';
import {FloorPlanDiscrepancy} from '../space/models/floor-plan-discrepancy.model';
import {BulkUpdateResults} from '../models/bulk-update-results';

@Injectable({
  providedIn: 'root'
})
export class DrawingService {

  private serviceName: string = 'DrawingService';

  public readonly ALLOWED_FILE_EXTENSIONS: Array<string> = ['.dxf'];

  public selectedDrawingSummaries: Array<DrawingSummary> = [];
  public selectedDrawingSummary: DrawingSummary = null;

  public selectedFloorPlanDiscrepancy: FloorPlanDiscrepancy = null;
  public selectedDiscrepancyRooms: Array<Room> = [];
  public selectedRoomsToAdd: Array<Room> = [];
  public roomBulkUpdateResults: BulkUpdateResults = null;

  public refreshDrawingManagement$ = new BehaviorSubject<boolean>(false);

  constructor(private logger: LoggerService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }
}
