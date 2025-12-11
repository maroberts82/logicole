import {AfterContentInit, Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Observable, Subject} from 'rxjs';
import {Modality} from '../../../models/modality.model';
import {ModalityService} from '../../../services/modality.service';
import {Nomenclature} from '../../../../classification/nomenclature/models/nomenclature.model';
import {NgForm} from '@angular/forms';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {finalize, map, takeUntil} from 'rxjs/operators';
import {RouteModalityConstants} from '../../../constants/route-modality.constants';
import {Consultant} from '../../../../consultant/models/consultant.model';
import {ModalityApiService} from '../../../services/modality-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ModalityDocumentation} from '../../../models/modality-documentation.model';

@Component({
  selector: 'lc-modality-edit',
  templateUrl: './modality-edit.component.html',
  styleUrls: []
})
export class ModalityEditComponent implements OnInit, AfterContentInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  @Input() public newModality: boolean = false;
  @Input() public modality: Modality = new Modality();
  @Input() public nomenclatures: Nomenclature[] = [];
  @Input() public consultants: Consultant[] = [];
  @Output() public editChange: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output() public updateModality: EventEmitter<Modality> = new EventEmitter<Modality>();

  public editModality: Modality = new Modality();

  @ViewChild('editModalityForm') public editModalityForm: NgForm;
  @ViewChild('docRequirementForm') public docRequirementForm: NgForm;

  public nomenclatureOptions$: Observable<Array<Nomenclature>> = new Observable<Array<Nomenclature>>();
  public loadingNomenclatureOptions: boolean = false;

  public consultantOptions$: Observable<Consultant[]> = new Observable<Consultant[]>();
  public loadingConsultantOptions: boolean = false;

  public title: string;
  public docRequirementCopy: ModalityDocumentation = new ModalityDocumentation();
  public showDocRequirementCard: boolean = false;
  public docRequirementsFullList: ModalityDocumentation[] = [];
  public docRequirementsDisplayList: ModalityDocumentation[] = [];
  public loadingDocRequirements: boolean = false;
  public newDocRequirement: boolean = false;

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

  constructor(public modalityApiService: ModalityApiService,
              public modalityService: ModalityService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private utilService: UtilService) { }

  public ngOnInit(): void {
    this.nomenclatureOptions$ = this.loadNomenclatureOptions();
    this.consultantOptions$ = this.loadConsultantOptions();
    this.editModality = new Modality(this.modality);
    this.docRequirementsFullList = this.editModality.documentationRequirements;
  }

  public ngAfterContentInit() {
    setTimeout(() => {
      if (this.documentationRequirementsDataWrapper) {
        this.documentationRequirementsDataWrapper.populateDataList(this.docRequirementsFullList);
      }
    });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadNomenclatureOptions(): Observable<Nomenclature[]> {
    this.loadingNomenclatureOptions = true;
    if (!this.utilService.isArrayNullOrEmpty(this.nomenclatures)) {
      this.nomenclatures = this.nomenclatures.map(x => new Nomenclature(x));
    }
    return this.modalityService.getNomenclaturesWithoutModality().pipe(
      map((results: Array<Nomenclature>) => {
        if (!this.utilService.isArrayNullOrEmpty(this.nomenclatures)) {
          results = results.concat(this.nomenclatures); // Add nomenclatures that belong to current modality
        }
        const sortedResults = this.utilService.sortByName(results, 'nomenclatureCode');
        return sortedResults.map(x => new Nomenclature(x));
      }),
      finalize(() => this.loadingNomenclatureOptions = false));
  }

  public loadConsultantOptions(): Observable<Consultant[]> {
    this.loadingConsultantOptions = true;
    if (!this.utilService.isArrayNullOrEmpty(this.consultants)) {
      this.consultants = this.consultants.map(x => new Consultant(x));
    }
    return this.modalityApiService.getAllActiveConsultantsByOrg().pipe(
      map((results: Consultant[]) => {
        if (!this.utilService.isArrayNullOrEmpty(this.consultants)) {
          results = results.concat(this.consultants); // Add consultants that belong to current modality

          // Filter out dupes
          results = results.filter((ref, index, array) => array.findIndex(t => t.id === ref.id) === index);
        }
        const sortedResults = results.map(x => new Consultant(x));
        return this.utilService.sortByName(sortedResults, 'fullName');
      }),
      finalize(() => this.loadingConsultantOptions = false));
  }

  public save(): void {
    if (this.editModalityForm.valid) {
      const nomenclatureIds: string[] = this.nomenclatures.map(nomenclature => {
        return nomenclature.id;
      });
      const consultantIds: string[] = this.consultants.map((consultant: Consultant) => {
        return consultant.id;
      });
      if (this.newModality) {
        this.modalityService.createModality(this.editModality, nomenclatureIds, consultantIds)
          .pipe(takeUntil(this.destroy$))
          .subscribe(modality => {
            this.notificationService.successMsg('Modality created');
            this.modalityService.refreshModalitySearch$.next(true);
            this.editChange.emit(false);
            this.navigationService.navigateToStateWithDataParameters(RouteModalityConstants.MODALITY_DETAILS, {id: modality.id});
          });
      } else {
        this.modalityService.saveModality(this.editModality, nomenclatureIds, consultantIds)
          .pipe(takeUntil(this.destroy$))
          .subscribe(modality => {
            this.notificationService.successMsg('Modality saved');
            this.modalityService.refreshModalitySearch$.next(true);
            this.editChange.emit(false);
            this.updateModality.emit(modality);
          });
      }
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editModalityForm));
    }
  }

  public cancel(): void {
    this.editModality = new Modality(this.modality);
    this.editChange.emit(false);
  }

  public initiateNewDocRequirement() {
    this.newDocRequirement = true;
    this.title = 'New Documentation Requirement';
    this.docRequirementCopy = new ModalityDocumentation();
    this.showDocRequirementCard = true;
  }

  public cancelDocRequirement(): void {
    this.showDocRequirementCard = false;
  }

  public saveDocRequirement() {
    if (this.docRequirementForm.valid) {
      let hasDupe: boolean = false;
      this.docRequirementsFullList.forEach((docReq: ModalityDocumentation) => {
        if (docReq.name.toLowerCase() === this.docRequirementCopy.name.toLowerCase() &&
          docReq.docId !== this.docRequirementCopy.docId) {
          this.notificationService.errorMsg('Documentation Requirement with Name of ' + this.docRequirementCopy.name + ' already exists');
          hasDupe = true;
        }
      });

      if (hasDupe) {
        return;
      }

      if (this.newDocRequirement) {
        this.docRequirementsFullList.push(this.docRequirementCopy);
        this.newDocRequirement = false;
      } else {
        const index = this.docRequirementsFullList.findIndex((docReq: ModalityDocumentation) => docReq.docId === this.docRequirementCopy.docId);
        if (index > -1) {
          this.docRequirementsFullList[index] = this.utilService.deepCopy(this.docRequirementCopy);
        }
      }
      if (this.documentationRequirementsDataWrapper) {
        this.documentationRequirementsDataWrapper.populateDataList(this.docRequirementsFullList);
      }
      this.showDocRequirementCard = false;
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.docRequirementForm));
    }
  }

  public trackDocRequirements(index: number, doc: ModalityDocumentation): string {
    return doc.docId;
  }

  public onEditDocRequirement(doc: ModalityDocumentation) {
    this.newDocRequirement = false;
    this.docRequirementCopy = this.utilService.deepCopy(doc);
    this.title = 'Edit Documentation Requirement';
    this.showDocRequirementCard = true;
  }

  public removeDocRequirement(doc: ModalityDocumentation) {
    const index = this.docRequirementsFullList.findIndex(docReq => docReq.docId === doc.docId);
    if (index > -1) {
      this.docRequirementsFullList.splice(index, 1);
      if (this.documentationRequirementsDataWrapper) {
        this.documentationRequirementsDataWrapper.populateDataList(this.docRequirementsFullList);
      }
    }
  }

}
