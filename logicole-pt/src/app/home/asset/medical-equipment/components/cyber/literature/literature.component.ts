import {Component, OnInit, ViewChild} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {MedicalEquipmentLiterature} from '../../../models/medical-equipment-literature.model';
import {NgForm} from '@angular/forms';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-literature',
  templateUrl: './literature.component.html'
})

export class LiteratureComponent implements OnInit {

  public equipmentCopy: Asset;
  public literatureListEdit: Array<MedicalEquipmentLiterature> = [];
  public deleteLiteratureList: Array<string> = [];

  public collapsed: boolean = false;
  public isLiteratureEditable: boolean = true;
  public isLiteratureEditing: boolean = false;
  public isLiteratureNew: boolean = false;

  @ViewChild('editLiteratureForm') public editLiteratureForm: NgForm;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelLiteratureEdit() {
    this.isLiteratureEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditLiteratureInformation() {
    this.isLiteratureEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onNewLiteratureClicked() {
    const newLiterature: MedicalEquipmentLiterature = new MedicalEquipmentLiterature();

    this.isLiteratureNew = true;
    this.isLiteratureEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;

    newLiterature.location = '';
    newLiterature.title = '';
    delete newLiterature.isMarkedForDelete;
    this.literatureListEdit.push(newLiterature);
  }

  public onSaveLiteratureInformation() {
    this.isLiteratureEditing = false;
  }

  public onRemoveLiterature(index: number) {
    if (!this.utilService.isNullOrEmpty(this.literatureListEdit[index])) {
      this.literatureListEdit.splice(index, 1);
    }
  }
}
