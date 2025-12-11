import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {AssetService} from '../../services/asset.service';
import {NotificationService} from '../../../../../services/core';
import {UtilService} from '../../../../../services/util.service';
import {Asset} from '../../models/asset.model';
import {takeUntil} from 'rxjs/operators';
import {PartsInformation} from '../../models/parts-information.model';
import {NgForm} from '@angular/forms';
import {PipelineInformation} from '../../models/pipeline-information.model';
import {EquipmentInformation} from '../../models/equipment-information.model';
import {NotesInformation} from '../../models/notes-information.model';
import {Note} from '@lc-app-models';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-parts',
  templateUrl: './parts.component.html',
  styleUrls: []
})
export class PartsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public partsCollapsed: boolean = false;
  public pipelineCollapsed: boolean = false;
  public equipmentCollapsed: boolean = false;
  public notesCollapsed: boolean = false;
  public isPartsEditing: boolean = false;
  public isPipelineEditing: boolean = false;
  public isEquipmentEditing: boolean = false;
  public isNotesEditing: boolean = false;
  public assetCopy: Asset;
  public partsInformation: PartsInformation = new PartsInformation();
  public pipelineInformation: PipelineInformation = new PipelineInformation();
  public equipmentInformation: EquipmentInformation = new EquipmentInformation();
  public notesInformation: NotesInformation = new NotesInformation();

  // Fake data until parts model is online.
  public manufacturer: string = 'Insitu';
  public description: string = 'Battery, nonrechargeable';
  public partNum: string = '003-360013R00';
  public itemId: string = '6135009857845';
  public ciic: string = 'J';
  public hazmat: string = 'Yes';
  public expirationType: string = '1 - Cannot be extended';
  public shelfLifeMonths: string = 'Type 1 - 48 months';
  public customer: string = '405761';
  public contractType: string = 'Blanket Purchase Agreemant';
  public customerItemDescription: string = 'Battery, AA nonrchrg, 24S';
  public unitOfPurchase: string = 'Box';
  public unitOfPurchaseQty: string = '24';
  public unitOfPurchasePrice: string = '10.00';
  public unitOfMeasure: string = 'Box';
  public unitOfMeasureQty: string = '24';
  public unitOfMeasurePrice: string = '10.00';
  public location: string = 'Default';
  public level: string = '5';
  public reorderPoint: string = '3';
  public levelType: string = 'Core';
  public binLocation: string = 'Shelf:8, Bin: 4';
  public onHandQuantity: number = 2;
  public reservedQuantity: number = 0;
  public cumulativeDueInQuantity: number = 0;
  public requiredQuantity: number = 0;
  public availableQuantity: number = 2;
  public selectedLevelValue: number = 0;
  public notes: Array<Note> = [];
  public isHazmat: boolean = false;
  public isPvStocked: boolean = false;
  public isCriticalItem: boolean = false;
  public isResale: boolean = false;

  private coreValue = 0;
  private staticOption = 1;
  private nonStockedOption = 2;

  public editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;

  public levelTypeOptions: Array<any> = [
    {
      id: 'coreOption',
      label: 'Core',
      value: this.coreValue,
      displayed: true
    },
    {
      id: 'staticOption',
      label: 'Static',
      value: this.staticOption,
      displayed: true
    },
    {
      id: 'nonStockedOption',
      label: 'Non Stocked',
      value: this.nonStockedOption,
      displayed: true
    }
  ];

  @ViewChild('editPartsForm') public editPartsForm: NgForm;
  @ViewChild('editPipelineForm') public editPipelineForm: NgForm;
  @ViewChild('editEquipmentForm') public editEquipmentForm: NgForm;
  @ViewChild('editNotesForm') public editNotesForm: NgForm;

  constructor(public assetService: AssetService,
              public notificationService: NotificationService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    // For fake data. Remove when parts model online.
    this.assetService.selectedAsset.partsInformation = new PartsInformation();
    this.assetService.selectedAsset.partsInformation.ciic = 'J';
    this.assetService.selectedAsset.partsInformation.notes = this.notes;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private initializePartsInformation(): void {
  }

  public editPartsInformation() {
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.isPartsEditing = true;
    this.assetService.editingAnyComponent = true;
    this.initializePartsInformation();
  }

  public cancelPartsEdit() {
    this.isPartsEditing = false;
    this.assetService.editingAnyComponent = false;
    this.assetService.selectedAsset = this.assetCopy;
  }

  public savePartsInformation(): void {
    if (this.editPartsForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editPartsForm));
    } else {
      this.partsInformation = this.assetService.selectedAsset.partsInformation;

      this.assetService.savePartsInformation(this.assetService.selectedAsset.id, this.partsInformation)
        .pipe(takeUntil(this.destroy$))
        .subscribe((asset) => {
          this.assetService.selectedAsset = asset;
          this.notificationService.successMsg('Parts information saved');
          this.isPartsEditing = false;
          this.assetService.editingAnyComponent = false;
        });
    }
  }

  private initializePipelineInformation(): void {
  }

  public editPipelineInformation() {
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.isPipelineEditing = true;
    this.assetService.editingAnyComponent = true;
    this.initializePartsInformation();
  }

  public cancelPipelineEdit() {
    this.isPipelineEditing = false;
    this.assetService.editingAnyComponent = false;
    this.assetService.selectedAsset = this.assetCopy;
  }

  public savePipelineInformation(): void {
    if (this.editPipelineForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editPipelineForm));
    } else {
      this.pipelineInformation = this.assetService.selectedAsset.pipelineInformation;

      this.assetService.savePipelineInformation(this.assetService.selectedAsset.id, this.pipelineInformation)
        .pipe(takeUntil(this.destroy$))
        .subscribe((asset) => {
          this.assetService.selectedAsset = asset;
          this.notificationService.successMsg('Pipeline Consumption information saved');
          this.isPipelineEditing = false;
          this.assetService.editingAnyComponent = false;
        });
    }
  }

  private initializeEquipmentInformation(): void {
  }

  public editEquipmentInformation() {
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.isEquipmentEditing = true;
    this.assetService.editingAnyComponent = true;
    this.initializePartsInformation();
  }

  public cancelEquipmentEdit() {
    this.isEquipmentEditing = false;
    this.assetService.editingAnyComponent = false;
    this.assetService.selectedAsset = this.assetCopy;
  }

  public saveEquipmentInformation(): void {
    if (this.editEquipmentForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editEquipmentForm));
    } else {
      this.equipmentInformation = this.assetService.selectedAsset.equipmentInformation;

      this.assetService.saveEquipmentInformation(this.assetService.selectedAsset.id, this.equipmentInformation)
        .pipe(takeUntil(this.destroy$))
        .subscribe((asset) => {
          this.assetService.selectedAsset = asset;
          this.notificationService.successMsg('Equipment information saved');
          this.isEquipmentEditing = false;
          this.assetService.editingAnyComponent = false;
        });
    }
  }

  public addPartsNote(note: Note): void {
    this.assetService.addPartsNote(this.assetService.selectedAsset.id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.assetService.selectedAsset.partsInformation.notes = response.partsInformation.notes;
      this.notificationService.successMsg('Note added successfully');
    });
  }

  public savePartsNote(note: Note): void {
    this.assetService.savePartsNote(this.assetService.selectedAsset.id, note).subscribe((response) => {
      this.assetService.selectedAsset.partsInformation.notes = response.partsInformation.notes;
    });
  }

  public removePartsNote(note: Note): void {
    let noteKeyValue: string =  note.noteId;
    if ((noteKeyValue === null) || (noteKeyValue.trim() === '') ) {
      noteKeyValue = note.noteText;
    }

    this.assetService.deletePartsNote(this.assetService.selectedAsset.id, noteKeyValue).subscribe((response) => {
      let newNotes: Note[] = response.partsInformation.notes;
      if ((newNotes === null) || (typeof (newNotes) === 'undefined')) {
        newNotes = [];
      }
      this.assetService.selectedAsset.partsInformation.notes = newNotes;
    });
  }

  public refreshNotes(): void {
  }
}
