import { ApiService } from '../../../../services/api.service';
import { ApiConstants } from '@lc-constants/*';
import { AuthenticationService, LoggerService } from '@lc-services/*';
import { HttpClient } from '@angular/common/http';
import { LoaderService } from '../../../../services/loader.service';
import { AbiRecordNavigationService } from './abi-record-navigation.service';
import { ViewModeType } from '../models/view-mode-type.enum';
import { MatchOptionType } from '../models/match-option-type.enum';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AbiCatalogStagingRecord } from '../models/abi-catalog-staging-record.model';
import { AbiCatalogStatistics } from '../models/abi-catalog-statistics.model';
import {FileRef} from '@lc-app-models';

@Injectable()
export class AbiStagingManagementApiService extends ApiService {
    public lastViewMode: string = null;
    public lastMatchOption: string = null;
    public lastPageNumber: any;
    public lastRowsPerPage: any;
    public packagingEditModeEnabled: boolean = false;
    public allowPublishedRecordEditing: boolean = false;

    constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService,
        private abiRecordNavigationService: AbiRecordNavigationService) {
        super(ApiConstants.ABI_STAGING_API, logger, http, authenticationService, loaderService);
        this.lastPageNumber = 1;
        this.lastRowsPerPage = 25;
    }

    public goToPageIndex(pageIndex: number): void {
        this.abiRecordNavigationService.goToPageIndex(pageIndex);
    }

    public setInitialRecord(record: any): void {
        this.abiRecordNavigationService.setInitialRecord(record);
    }

    public resetSelectedRecord(): void {
        this.abiRecordNavigationService.resetSelectedRecord();
    }

    public selectedRecordHasChanges(): boolean {
        return this.abiRecordNavigationService.selectedRecordHasChanges(false);
    }

    public updateProductsDataRecord(updatedRecord: any): void {
        this.abiRecordNavigationService.updateProductsDataRecord(updatedRecord);
    }

    public searchRecords(mode: string, matchOption: string, filterData: string): Observable<AbiCatalogStagingRecord[]> {
        return this.get(`searchRecords?mode=${mode}&matchOption=${matchOption}&filterData=${encodeURIComponent(filterData)}`);
    }

    public getRecordById(id: string) {
        return this.get(`getRecordById?id=${id}`);
    }

    public updateRecord(updatedRecord) {
        if (updatedRecord !== null) {
            if ('selected' in updatedRecord) {
                delete updatedRecord.selected;
            }
            this.clearIndexFromPackaging(updatedRecord.packaging);
        }
        this.removeIndexFromPackagingEntriesOnRecord(updatedRecord);
        return this.post('updateRecord', updatedRecord);
    }

    public createRecord() {
        return this.get('createRecord');
    }

    public deleteRecord(recordToDelete) {
        if (recordToDelete !== null) {
            if ('selected' in recordToDelete) {
                delete recordToDelete.selected;
            }
            this.clearIndexFromPackaging(recordToDelete.packaging);
        }
        this.removeIndexFromPackagingEntriesOnRecord(recordToDelete);
        return this.post('deleteRecord', recordToDelete);
    }

    public getStatistics(): Observable<AbiCatalogStatistics> {
        return this.get('getStatistics');
    }

    public canRecordBeApproved(recordToApprove) {
        return this.post('canRecordBeApproved', recordToApprove);
    }

    public requestApprovalForRecord(recordRequestingApproval) {
        return this.post('requestApprovalForRecord', recordRequestingApproval);
    }

    public approveRecord(recordToApprove) {
        return this.post('approveRecord', recordToApprove);
    }

    public markRecordIncomplete(id: string) {
        return this.get(`markRecordIncomplete?id=${id}`);
    }

    public generateGHXItemMasterSpreadsheet() {
        return this.get('generateGHXItemMasterSpreadsheet');
    }

    public generateMmcExceptionReport() {
        return this.get('generateMmcExceptionReport');
    }

    public getStagingRequests(showSubtasks: boolean) {
        return this.get('getStagingRequests?showSubtasks=' + showSubtasks);
    }

    public autoPurgeOldRequests() {
        return this.get('autoPurgeOldRequests');
    }

    public getPriorStagingRequestCount(olderThanDays: number) {
        return this.get(`getPriorStagingRequestCount?olderThanDays=${olderThanDays}`);
    }

    public deleteStagingRequest(stagingRequestId: string) {
        return this.get(`deleteStagingRequest?stagingRequestId=${stagingRequestId}`);
    }

    public deletePriorStagingRequests(olderThanDays: number) {
        return this.get(`deletePriorStagingRequests?olderThanDays=${olderThanDays}`);
    }

    public getDownloadFiles() {
        return this.get('getDownloadFiles');
    }

    public downloadABiFile(id) {
        return this.getArrayBuffer(`downloadABiFile?id=${id}`);
    }

    public deleteABiFile(id) {
        return this.get(`deleteABiFile?id=${id}`);
    }

    public getScriptProExtractUploadRelativePath() {
        return this.get('getScriptProExtractUploadRelativePath');
    }

    public getGhxExtractUploadRelativePath() {
        return this.get('getGhxExtractUploadRelativePath');
    }

    public applyStagingChangesToProduction(startIndex: number, finalEndIndex: number, chunkSize: number) {
        return this.get('applyStagingChangesToProduction?startIndex=' + startIndex +
            '&finalEndIndex=' + finalEndIndex +
            '&chunkSize=' + chunkSize);
    }

    public getInUseRecordsCount() {
        return this.get('getInUseRecordsCount');
    }

    public updateStagingImplantAttributes() {
        return this.get('updateStagingImplantAttributes');
    }

    public updateGenericIdUnspscMapAttributes() {
        return this.get('updateGenericIdUnspscMapAttributes');
    }

    public updateUnspscCriticalItemCategoryMapAttributes(){
        return this.get('updateUnspscCriticalItemCategoryMapAttributes');
    }

    public applyNsnsToPackagingRecords() {
        return this.get('applyNsnsToPackagingRecords');
    }

    public promoteApprovalCandidates(catalogSource: string) {
        return this.get(`promoteApprovalCandidates?catalogSource=${catalogSource}`);
    }

    public applyCasingExceptions() {
      return this.get('applyCasingExceptions');
    }

    public generateStagingEditingSpreadsheet(mode: string, matchOption: string, filterData: string) {
        return this.get(`generateStagingEditingSpreadsheet?mode=${mode}&matchOption=${matchOption}&filterData=${filterData}`);
    }

    public generatePackagingWorksheet(mode: string, matchOption: string, filterData: string) {
        return this.get(`generatePackagingWorksheet?mode=${mode}&matchOption=${matchOption}&filterData=${filterData}`);
    }

    public generateSiteCatalogNoABiRecordWorksheet(minimumGroupSize: number, minimumOrderAmount: number, mmcIdExists: boolean, manufacturerNameRange: string) {
        return this.get('generateSiteCatalogNoABiRecordWorksheet' +
            '?minimumGroupSize=' + minimumGroupSize +
            '&minimumOrderAmount=' + minimumOrderAmount +
            '&mmcExists=' + mmcIdExists +
            '&manufacturerNameRange=' + encodeURIComponent(manufacturerNameRange));
    }

    public getFileRefsByIds(fileIds: string[]): Observable<FileRef[]> {
      return this.post('getFileRefsByIds', fileIds);
    }

    public validateRecord(record) {
        if (record !== null) {
            if ('selected' in record) {
                delete record.selected;
            }
            this.clearIndexFromPackaging(record.packaging);
        }
        this.removeIndexFromPackagingEntriesOnRecord(record);
        return this.post('validateRecord', record);
    }

    public setLastViewModeByViewModeType(viewMode: ViewModeType) {
        this.lastViewMode = this.convertViewModeTypeToString(viewMode);
    }

    public setLastMatchOptionByMatchOptionType(matchOption: MatchOptionType) {
        this.lastMatchOption = this.convertMatchOptionTypeToString(matchOption);
    }

    public getLastViewMode(): string {
        return this.lastViewMode;
    }

    public getLastMatchOption(): string {
        return this.lastMatchOption;
    }

    public getViewModeStrings(): Array<string> {
        const viewModeStrings: Array<string> = [];
        viewModeStrings.push('Show In Use Records');
        viewModeStrings.push('Show Incomplete Records');
        viewModeStrings.push('Show Incomplete In Use Records');
        viewModeStrings.push('Show Merged Records');
        viewModeStrings.push('Show Records Being Merged');
        viewModeStrings.push('Show Records Pending Approval');
        viewModeStrings.push('Show Approved Records');
        viewModeStrings.push('Show Published Records');
        viewModeStrings.push('Show All Records');
        return viewModeStrings;
    }

    public getBusinessTierSearchMode(viewModeString: string): string {
        let mode: string;
        switch (viewModeString) {
            case 'Show In Use Records':
                mode = 'IN_USE';
                break;
            case 'Show Incomplete Records':
                mode = 'INCOMPLETE';
                break;
            case 'Show Incomplete In Use Records':
                mode = 'INCOMPLETE_IN_USE';
                break;
            case 'Show Merged Records':
                mode = 'MERGED';
                break;
            case 'Show Records Being Merged':
                mode = 'MERGING';
                break;
            case 'Show Records Pending Approval':
                mode = 'PENDING_APPROVAL';
                break;
            case 'Show Approved Records':
                mode = 'APPROVED';
                break;
            case 'Show Published Records':
                mode = 'PUBLISHED';
                break;
            case 'Show All Records':
            default:
                mode = 'ALL';
                break;
        }
        return mode;
    }

    public getMatchOptionStrings(): Array<string> {
        const matchOptionStrings: Array<string> = [];
        matchOptionStrings.push('Contains');
        matchOptionStrings.push('Begins With');
        matchOptionStrings.push('Ends With');
        return matchOptionStrings;
    }

    public getBusinessTierMatchOption(matchOptionString: string): string {
        let option: string;
        switch (matchOptionString) {
            case 'Contains':
                option = 'CONTAINS';
                break;
            case 'Begins With':
                option = 'BEGINS_WITH';
                break;
            case 'Ends With':
                option = 'ENDS_WITH';
                break;
            default:
                option = 'CONTAINS';
                break;
        }
        return option;
    }

    public convertViewModeStringToType(viewModeString: string): ViewModeType {
        let retVal: ViewModeType = ViewModeType.ShowAll;
        switch (viewModeString) {
            case 'Show Incomplete Records':
                retVal = ViewModeType.ShowIncomplete;
                break;
            case 'Show Records Being Merged':
                retVal = ViewModeType.ShowMerging;
                break;
            case 'Show Records Pending Approval':
                retVal = ViewModeType.ShowPendingApproval;
                break;
            case 'Show Approved Records':
                retVal = ViewModeType.ShowApproved;
                break;
            case 'Show Published Records':
                retVal = ViewModeType.ShowPublished;
                break;
            case 'Show In Use Records':
                retVal = ViewModeType.ShowInUse;
                break;
            case 'Show Merged Records':
                retVal = ViewModeType.ShowMerged;
                break;
            case 'Show All Records':
                retVal = ViewModeType.ShowAll;
                break;
        }
        return retVal;
    }

    public convertViewModeTypeToString(viewModeType: ViewModeType): string {
        let retVal: string = '';
        switch (viewModeType) {
            case ViewModeType.ShowIncomplete:
                retVal = 'Show Incomplete Records';
                break;
            case ViewModeType.ShowMerging:
                retVal = 'Show Records Being Merged';
                break;
            case ViewModeType.ShowPendingApproval:
                retVal = 'Show Records Pending Approval';
                break;
            case ViewModeType.ShowApproved:
                retVal = 'Show Approved Records';
                break;
            case ViewModeType.ShowPublished:
                retVal = 'Show Published Records';
                break;
            case ViewModeType.ShowMerged:
                retVal = 'Show Merged Records';
                break;
            case ViewModeType.ShowInUse:
                retVal = 'Show In Use Records';
                break;
            case ViewModeType.ShowAll:
            default:
                retVal = 'Show All Records';
                break;
        }
        return retVal;
    }

    public convertMatchOptionTypeToString(matchOptionType: MatchOptionType): string {
        let retVal: string = '';
        switch (matchOptionType) {
            case MatchOptionType.BeginsWith:
                retVal = 'Begins With';
                break;
            case MatchOptionType.EndsWith:
                retVal = 'Ends With';
                break;
            case MatchOptionType.Contains:
                retVal = 'Contains';
                break;
        }
        return retVal;
    }

    public applyIndexToPackagingEntries() {
        const packaging = this.abiRecordNavigationService.selectedRecord.packaging;
        if (packaging !== null) {
            for (let i = 0; i < packaging.length; i++) {
                packaging[i]['index'] = i;
            }
        }
    }

    public removeIndexFromPackagingEntries() {
        this.removeIndexFromPackagingEntriesOnRecord(this.abiRecordNavigationService.selectedRecord);
    }

    public removeIndexFromPackagingEntriesOnRecord(record: any) {
        const packaging = record.packaging;
        if (packaging !== null) {
            for (let i = 0; i < packaging.length; i++) {
                delete packaging[i]['index'];
            }
        }
    }

    private clearIndexFromPackaging(packagingArray: Array<any>): void {
        if ((packagingArray !== null) && (typeof packagingArray !== 'undefined')) {
            for (let i = 0; i < packagingArray.length; i++) {
                if ('index' in packagingArray[i]) {
                    delete packagingArray[i].index;
                }
            }
        }
    }

    public applyCasingAndSubstitutionRules(text: string): Observable<any> {
      return this.getText(`applyCasingAndSubstitutionRules?text=${text}`);
    }

}
