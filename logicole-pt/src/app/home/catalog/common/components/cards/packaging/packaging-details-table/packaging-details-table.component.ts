import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import { ControlContainer, NgForm } from '@angular/forms';
import {Item} from '../../../../../models/item.model';
import {UtilService} from '../../../../../../../services/util.service';
import {PackagingLabelsService} from '../../../../../services/packaging-labels/packaging-labels.service';
import {ElementConstants} from '@lc-constants/*';
import {CatalogPermissionsUtilityService} from '../../../../../services/catalog-permissions-utility/catalog-permissions-utility.service';

@Component({
  selector: 'lc-packaging-details-table',
  templateUrl: './packaging-details-table.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class PackagingDetailsTableComponent implements OnInit {
  @Input() public item: Item;
  @Input() public displayMode: string;
  @Input() public isReadOnly: boolean;

  @Output() public setPackageUnitDescriptions: EventEmitter<void> = new EventEmitter<void>();
  @Output() public addPackaging: EventEmitter<void> = new EventEmitter<void>();
  @Output() public editPackagingByRowIndex: EventEmitter<number> = new EventEmitter<number>();
  @Output() public deletePackagingByRowIndex: EventEmitter<number> = new EventEmitter<number>();
  @Output() public viewPackagingByRowIndex: EventEmitter<number> = new EventEmitter<number>();

  public labels: any = {};
  public isNsnManager: boolean = false;

  constructor(private utilService: UtilService,
              private packagingLabelsService: PackagingLabelsService,
              private catalogPermissionsUtilityService: CatalogPermissionsUtilityService) {
    this.labels = this.utilService.deepCopy(this.packagingLabelsService.labels);
  }

  public ngOnInit() {
    this.isNsnManager = this.catalogPermissionsUtilityService.isNsnManager();
  }

  public onEditButtonClicked(rowIndex: number): void {
    this.editPackagingByRowIndex.emit(rowIndex);
  }

  public onDeleteButtonClicked(rowIndex: any): void {
    this.deletePackagingByRowIndex.emit(rowIndex);
 }

  public onViewButtonClicked(rowIndex: any): void {
    this.viewPackagingByRowIndex.emit(rowIndex);
  }

  public onAddButtonClicked(): void {
    this.addPackaging.emit();
  }
}
