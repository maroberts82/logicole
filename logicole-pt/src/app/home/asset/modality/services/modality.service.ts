import {Injectable} from '@angular/core';
import {SearchInput} from '../../../../models/search-input.model';
import {ModalitySearch} from '../models/modality-search.model';
import {ModalityApiService} from './modality-api.service';
import {Modality} from '../models/modality.model';
import {BehaviorSubject, Observable} from 'rxjs';
import {ModalityDTO} from '../models/modality-dto.model';
import {Nomenclature} from '../../classification/nomenclature/models/nomenclature.model';
import {tap} from 'rxjs/operators';
import {Consultant} from '../../consultant/models/consultant.model';

@Injectable()
export class ModalityService {
  public refreshModalitySearch$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public editingAnyComponent: boolean = false;
  public selectedModality: Modality = new Modality();
  public selectedNomenclatures: Nomenclature[] = [];
  public selectedConsultants: Consultant[] = [];

  public modalitySearchInput: SearchInput = new SearchInput();
  public allModalitySearchRecords: Array<ModalitySearch> = [];
  public displayedModalitySearchResults: Array<ModalitySearch> = [];
  public modalitySearchRecords: Array<ModalitySearch> = [];

  constructor(private modalityApiService: ModalityApiService) { }

  public createModality(modality: Modality, nomenclatureIds: string[], consultantIds: string[]): Observable<Modality> {
    const modalityDTO: ModalityDTO = new ModalityDTO();
    modalityDTO.modality = modality;
    if (nomenclatureIds) {
      modalityDTO.nomenclatureIds = nomenclatureIds;
    }
    if (consultantIds) {
      modalityDTO.consultantIds = consultantIds;
    }
    return this.modalityApiService.createModality(modalityDTO);
  }

  public saveModality(modality: Modality, nomenclatureIds: string[], consultantIds: string[]): Observable<Modality> {
    const modalityDTO: ModalityDTO = new ModalityDTO();
    modalityDTO.modality = modality;
    if (nomenclatureIds) {
      modalityDTO.nomenclatureIds = nomenclatureIds;
    }
    if (consultantIds) {
      modalityDTO.consultantIds = consultantIds;
    }
    return this.modalityApiService.saveModality(modalityDTO);
  }

  public getModalityById(id: string): Observable<Modality> {
    return this.modalityApiService.getModalityById(id);
  }

  public getNomenclaturesWithoutModality(): Observable<Nomenclature[]> {
    return this.modalityApiService.getNomenclaturesWithoutModality();
  }

  public getNomenclaturesByModality(modalityId: string): Observable<Nomenclature[]> {
    return this.modalityApiService.getNomenclaturesByModality(modalityId).pipe(
      tap(nomenclatures => this.setSelectedNomenclatures(nomenclatures)));
  }

  public setSelectedModality(modality: Modality): void {
    this.selectedModality = new Modality(modality);
  }

  public setSelectedNomenclatures(nomenclatures: Nomenclature[]): void {
    this.selectedNomenclatures = nomenclatures.map(nomenclature => {
      return new Nomenclature(nomenclature);
    });
  }

  public getConsultantsByModality(modalityId: string): Observable<Consultant[]> {
    return this.modalityApiService.getActiveConsultantsByModality(modalityId).pipe(
      tap((consultants: Consultant[]) => this.setSelectedConsultants(consultants)));
  }

  public setSelectedConsultants(consultants: Consultant[]): void {
    this.selectedConsultants = consultants.map((consultant: Consultant) => {
      return new Consultant(consultant);
    });
  }

  public setModalityIsActive(id: string, isActive: boolean): Observable<Modality> {
    return this.modalityApiService.setModalityIsActive(id, isActive);
  }

  public getNomenclatureCountByModalityId(id: string): Observable<number> {
    return this.modalityApiService.getNomenclatureCountByModalityId(id);
  }
}
