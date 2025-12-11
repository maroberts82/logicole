import {CriticalCode} from '../models/critical-code.model';
import {DeferredCode} from '../models/deferred-code.model';
import {CommingledCode} from '../models/commingled-code.model';
import {Observable, of} from 'rxjs';
import {OperationalStatus} from '../../real-property/models/operational-status.model';
import {EquipmentReportingCode} from '../models/equipment-reporting-code.model';
import {Scope} from '../models/scope.model';
import {Managed} from '../models/managed.model';
import {AssociatedOrganization} from '../models/associated-organization.model';
import {OrganizationRef} from '@lc-app-models';
import {InvStratificationRef} from '../../inventory/models/inv-stratification-ref.model';

export class AssemblageLookupApiServiceMock {

  constructor() { }

  public getCommingledCodes() {
    const objects: CommingledCode[] = [];
    const data: CommingledCode = {
      id: '60905250d04eafd92e6aca86',
      code: 'C',
      description: 'Commingled',
      managedByNodeRef: {
        id: '58d0581bdf121dce611b7170',
        name: 'LogiCole',
        organizationIdentifier: '',
        ancestry: ',58d0581bdf121dce611b7170,',
        hashValue: 0,
        label: '',
        orgIdAndName: ''}
    };
    objects.push(data);
    return of(objects);
  }

  public getCriticalCodes() {
    const objects: CriticalCode[] = [];
    const data: CriticalCode = {
      id: '6001f89a4908d569f2abcd51',
      code: 'S',
      description: 'Supply-Expendable Non-Medical',
      managedByNodeRef: {
        id: '58d0581bdf121dce611b7170',
        name: 'LogiCole',
        organizationIdentifier: '',
        ancestry: ',58d0581bdf121dce611b7170,',
        hashValue: 0,
        label: '',
        orgIdAndName: ''}
    };
    objects.push(data);
    return of(objects);
  }

  public getDeferredCodes() {
    const objects: DeferredCode[] = [];
    const data: DeferredCode = {
      id: '60101d4beb444910352b4f89',
      code: 'D',
      description: 'Deferred',
      managedByNodeRef: {
        id: '58d0581bdf121dce611b7170',
        name: 'LogiCole',
        organizationIdentifier: '',
        ancestry: ',58d0581bdf121dce611b7170,',
        hashValue: 0,
        label: '',
        orgIdAndName: ''}
    };
    objects.push(data);
    return of(objects);
  }

  public getAssociatedOrganizationRefs (): Observable<AssociatedOrganization[]> {
    return  of([new AssociatedOrganization()]);
  }

  public getEquipmentReportingCodes(): Observable<EquipmentReportingCode[]> {
    return  of([new EquipmentReportingCode()]);
  }

  public getOperationalStatuses(): Observable<OperationalStatus[]> {
    return  of([new OperationalStatus()]);
  }

  public getScopes(): Observable<Scope[]> {
    return  of([new Scope()]);
  }

  public getManaged(): Observable<Array<Managed>> {
    return of (new Array(new Managed()));
  }

  public getEquipmentReportingCodesAll() {
    const objects: EquipmentReportingCode[] = [];
    const data: EquipmentReportingCode = {
      id: '6079e5c7d978f76dff281840',
      code: 'A',
      text: 'Applies to Primary Weapons and Equipment',
      managedByNodeRef: {
        id: '58d0581bdf121dce611b7170',
        name: 'LogiCole',
        organizationIdentifier: '',
        ancestry: ',58d0581bdf121dce611b7170,',
        hashValue: 0,
      label: '',
      orgIdAndName: ''}
    };
    objects.push(data);
    return of(objects);
  }

  public getOrganizationRefByAgencyAndType(targetTypeName: String): Observable<Array<OrganizationRef>> {
    return of([new OrganizationRef]);
  }

  public getStratificationRefs() {
    return  of([new InvStratificationRef()]);
  }

}

