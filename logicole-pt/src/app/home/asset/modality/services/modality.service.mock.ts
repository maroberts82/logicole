import {ModalitySearch} from '../models/modality-search.model';
import {Modality} from '../models/modality.model';
import {Nomenclature} from '../../classification/nomenclature/models/nomenclature.model';
import {SearchInput} from '../../../../models/search-input.model';
import {Observable, of} from 'rxjs';
import {Consultant} from '../../consultant/models/consultant.model';

export class ModalityServiceMock {
  public editingAnyComponent: boolean = false;
  public searchButtonClicked: boolean = false;
  public selectedModality: Modality = new Modality();
  public selectedNomenclatures: Nomenclature[] = [];
  public selectedConsultants: Consultant[] = [];

  public maxRecordCount: number = 500;

  public maxRecordInfoMessage: string;


  public modalitySearchInput: SearchInput = new SearchInput();
  public allModalitySearchRecords: Array<ModalitySearch> = [];
  public displayedModalitySearchResults: Array<ModalitySearch> = [];
  public modalitySearchRecords: Array<ModalitySearch> = [];

  constructor() {}

  public createModality(modality: Modality, nomenclatureIds: string[], consultantIds: string[]): Observable<Modality> {
    return of(new Modality());
  }

  public getModalityById(id: string): Observable<Modality> {
    return of(new Modality());
  }

  public getNomenclaturesWithoutModality(): Observable<Nomenclature[]> {
    return of([]);
  }

  public getNomenclaturesByModality(modalityId: string): Observable<Nomenclature[]> {
    return of([]);
  }

  public setModalityIsActive(id: string, isActive: boolean): Observable<Modality> {
    return of(new Modality());
  }

  public setSelectedModality(modality: Modality): void {
    this.selectedModality = new Modality(modality);
  }

  public setSelectedNomenclatures(nomenclatures: Nomenclature[]) {
    this.selectedNomenclatures = nomenclatures.map(nomenclature => {
      return new Nomenclature(nomenclature);
    });
  }

  public getNomenclatureCountByModalityId(id: string): Observable<number> {
    return of(0);
  }

  public getActiveConsultantsByModality(modalityId: string): Observable<Consultant[]> {
    return of([]);
  }

  public setSelectedConsultants(consultants: Consultant[]): void {
    this.selectedConsultants = consultants.map((consultant: Consultant) => {
      return new Consultant(consultant);
    });
  }

}
