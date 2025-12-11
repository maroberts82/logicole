import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import { ControlContainer, NgForm } from '@angular/forms';
import {Item} from '../../../../../models/item.model';
import {UtilService} from '../../../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {CatalogPermissionsUtilityService} from '../../../../../services/catalog-permissions-utility/catalog-permissions-utility.service';

@Component({
  selector: 'lc-nomenclature-table',
  templateUrl: './nomenclature-table.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class NomenclatureTableComponent implements OnInit {
  @Input() public item: Item;
  @Input() public displayMode: string;
  @Input() public isReadOnly: boolean;

  @Output() public setPackageUnitDescriptions: EventEmitter<void> = new EventEmitter<void>();
  @Output() public addNomenclature: EventEmitter<void> = new EventEmitter<void>();
  @Output() public editNomenclatureByRowIndex: EventEmitter<number> = new EventEmitter<number>();
  @Output() public deleteNomenclatureByRowIndex: EventEmitter<number> = new EventEmitter<number>();
  @Output() public viewNomenclatureByRowIndex: EventEmitter<number> = new EventEmitter<number>();

  public labels: any = {};
  public isNsnManager: boolean = false;

  constructor(private utilService: UtilService,
              private catalogPermissionsUtilityService: CatalogPermissionsUtilityService) {
    this.labels = {

      nomenclatureRefList: 'Nomenclature',
    };
  }

  public ngOnInit() {
    this.isNsnManager = this.catalogPermissionsUtilityService.isNsnManager();
  }

  public onEditButtonClicked(rowIndex: any): void {
    this.editNomenclatureByRowIndex.emit(rowIndex);
  }

  public onDeleteButtonClicked(rowIndex: any): void {
    this.deleteNomenclatureByRowIndex.emit(rowIndex);
 }

  public onViewButtonClicked(rowIndex: any): void {
    this.viewNomenclatureByRowIndex.emit(rowIndex);
  }

  public onAddButtonClicked(): void {
    this.addNomenclature.emit();
  }
}
