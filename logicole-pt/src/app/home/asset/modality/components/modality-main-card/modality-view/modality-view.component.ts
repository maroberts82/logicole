import {AfterContentInit, Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {Modality} from '../../../models/modality.model';
import {Nomenclature} from '../../../../classification/nomenclature/models/nomenclature.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementModalityConstants} from '../../../constants/element-modality.constants';
import {Consultant} from '../../../../consultant/models/consultant.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ModalityDocumentation} from '../../../models/modality-documentation.model';

@Component({
  selector: 'lc-modality-view',
  templateUrl: './modality-view.component.html',
  styleUrls: []
})
export class ModalityViewComponent implements OnInit, AfterContentInit {

  @Input() public modality: Modality = new Modality();
  @Input() public nomenclatures: Nomenclature[] = [];
  @Input() public consultants: Consultant[] = [];
  @Output() public editChange: EventEmitter<boolean> = new EventEmitter<boolean>();

  public canEdit: boolean = false;

  public loadingDocRequirements: boolean = false;
  public docRequirementsFullList: ModalityDocumentation[] = [];
  public docRequirementsDisplayList: ModalityDocumentation[] = [];

  @ViewChild('documentationRequirementsDataWrapper')
  public documentationRequirementsDataWrapper: LcDataWrapperComponent;
  public documentationRequirementsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'documentationRequirementsDataWrapper',
    title: 'Documentation Requirements',
    isInnerObject: true,
    dataFields: [
      {name: 'name', label: 'Name', filterable: true, sortable: true},
      {name: 'location', label: 'Location', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 5
    },
    isCollapsible: true
  };

  constructor(private permissionService: PermissionService) { }

  public ngOnInit(): void {
    this.canEdit = this.permissionService.checkElements(ElementModalityConstants.MODALITY_EDIT);
    this.docRequirementsFullList = this.modality.documentationRequirements;
  }

  public ngAfterContentInit() {
    setTimeout(() => {
      if (this.documentationRequirementsDataWrapper) {
        this.documentationRequirementsDataWrapper.populateDataList(this.docRequirementsFullList);
      }
    });
  }

  public clickEdit(): void {
    this.editChange.emit(true);
  }

  public trackDocRequirements(index: number, doc: ModalityDocumentation): string {
    return doc.docId;
  }

}
