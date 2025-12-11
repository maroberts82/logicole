import {Injectable} from '@angular/core';
import {Assemblage} from '../models/assemblage.model';
import {Inventory} from '../models/inventory.model';
import {NotificationService} from '@lc-services/*';
import {AssemblageService} from './assemblage.service';
import {UtilService} from '../../../services/util.service';

@Injectable({
  providedIn: 'root'
})
export class AssemblageInventoryCycleService {

  public static readonly INVENTORY_CYCLE_30_DAYS: string = '30 Days';
  public static readonly INVENTORY_CYCLE_60_DAYS: string = '60 Days';
  public static readonly INVENTORY_CYCLE_90_DAYS: string = '90 Days';
  public static readonly INVENTORY_CYCLE_180_DAYS: string = '180 Days';
  public static readonly INVENTORY_CYCLE_12_MONTHS: string = '12 Months';
  public static readonly INVENTORY_CYCLE_24_MONTHS: string = '24 Months';

  public inventoryCycleOptions: String[] = ['',
    AssemblageInventoryCycleService.INVENTORY_CYCLE_30_DAYS,
    AssemblageInventoryCycleService.INVENTORY_CYCLE_60_DAYS,
    AssemblageInventoryCycleService.INVENTORY_CYCLE_90_DAYS,
    AssemblageInventoryCycleService.INVENTORY_CYCLE_180_DAYS,
    AssemblageInventoryCycleService.INVENTORY_CYCLE_12_MONTHS,
    AssemblageInventoryCycleService.INVENTORY_CYCLE_24_MONTHS];

  constructor(private assemblageService: AssemblageService,
              private utilService: UtilService,
              private notificationService: NotificationService) { }

  public calculateNextInventoryDue(inventoryCycle: string, lastDate: Date): Date {

    lastDate = new Date(lastDate);
    const nextInventoryDue = new Date();

    if (inventoryCycle && lastDate) {

      nextInventoryDue.setMonth(lastDate.getMonth());
      nextInventoryDue.setDate(lastDate.getDate());
      nextInventoryDue.setFullYear(lastDate.getFullYear());

      if (inventoryCycle === AssemblageInventoryCycleService.INVENTORY_CYCLE_30_DAYS) {
        nextInventoryDue.setDate(lastDate.getDate() + 30);
      } else if (inventoryCycle === AssemblageInventoryCycleService.INVENTORY_CYCLE_60_DAYS) {
        nextInventoryDue.setDate(lastDate.getDate() + 60);
      } else if (inventoryCycle === AssemblageInventoryCycleService.INVENTORY_CYCLE_90_DAYS) {
        nextInventoryDue.setDate(lastDate.getDate() + 90);
      } else if (inventoryCycle === AssemblageInventoryCycleService.INVENTORY_CYCLE_180_DAYS) {
        nextInventoryDue.setDate(lastDate.getDate() + 180);
      } else if (inventoryCycle === AssemblageInventoryCycleService.INVENTORY_CYCLE_12_MONTHS) {
        nextInventoryDue.setFullYear(lastDate.getFullYear() + 1);
      } else if (inventoryCycle === AssemblageInventoryCycleService.INVENTORY_CYCLE_24_MONTHS) {
        nextInventoryDue.setFullYear(lastDate.getFullYear() + 2);
      }
    }

    return nextInventoryDue;
  }

  public setDaysUntilInventoryDue(assemblage: Assemblage, dueInTime: number) {

    if (assemblage.inventory && assemblage.inventory.nextDate) {

      const today: Date = new Date();
      const nextDate: Date = new Date(assemblage.inventory.nextDate);

      const todayUtc = Date.UTC(today.getFullYear(), today.getMonth(), today.getDate());
      const nextDateUtc = Date.UTC(nextDate.getFullYear(), nextDate.getMonth(), nextDate.getDate());

      let days: number = Math.floor((nextDateUtc - todayUtc) / (1000 * 60 * 60 * 24));

      if (days < 0) {
        if (dueInTime === 0) {
          assemblage.inventory.daysUntilDue = String(days * -1);
          assemblage.inventory.isPastDue = true;
        } else {
          assemblage.inventory.daysUntilDue = 'Past Due';
          assemblage.inventory.isPastDue = true;
        }
      } else {
        assemblage.inventory.daysUntilDue = String(days);
        assemblage.inventory.isPastDue = false;
      }
    }
  }

  public validateInventoryCycle(inventory: Inventory, assemblage: string): boolean {
    let isValid: boolean = true;
    if (!this.hasInventoryCycle(inventory.cycle) && this.hasLastInventoryDate(inventory.lastDate)) {
      this.notificationService.errorMsg('Inventory Cycle is required if a Last Inventory Date is entered for Assemblage ' + assemblage);
      isValid = false;
    }
    return isValid;
  }

  public validateLastInventoryDate(inventory: Inventory, assemblage: string): boolean {
    let isValid: boolean = true;

    if (this.hasLastInventoryDate(inventory.lastDate)) {
      if (!this.utilService.isValidDate(inventory.lastDate)) {
        this.notificationService.errorMsg('Last Inventory Date must be a valid date for Assemblage ' + assemblage);
        isValid = false;
      }
      if (this.utilService.isFutureDate(inventory.lastDate)) {
        this.notificationService.errorMsg('Last Inventory Date cannot be a future date for Assemblage ' + assemblage);
        isValid = false;
      }
    } else {
      if (this.hasInventoryCycle(inventory.cycle)) {
        this.notificationService.errorMsg('Last Inventory Date is required if an Inventory Cycle is entered for Assemblage ' + assemblage);
        isValid = false;
      }
    }

    return isValid;
  }

  public hasInventoryCycleAndLastDate(inventoryCycle: string, lastInventoryDate: Date): boolean {
    return this.hasInventoryCycle(inventoryCycle) && this.hasLastInventoryDate(lastInventoryDate);
  }

  public hasInventoryCycle(inventoryCycle: string): boolean {
    return !(!inventoryCycle || this.utilService.isStringNullOrEmpty(inventoryCycle));
  }

  public hasLastInventoryDate(lastInventoryDate: Date): boolean {
    return !(!lastInventoryDate || this.utilService.isNullOrUndefined(lastInventoryDate));
  }
}
