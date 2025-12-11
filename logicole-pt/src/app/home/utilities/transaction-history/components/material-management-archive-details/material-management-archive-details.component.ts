import {Component, OnDestroy, OnInit} from '@angular/core';
import {RouteUtilitiesConstants} from '../../../constants/route-utilities.constants.ts';
import {Transition} from '@uirouter/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {Subject} from 'rxjs';
import {LegacyMaterialManagementHistory} from '../../models/archive-models/legacy-material-management-history-data.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {LegacyDmlssHistoryApiService} from '../../services/legacy-dmlss-history-api.service';
import {LegacyDmlssHistoryService} from '../../services/legacy-dmlss-history.service';

@Component({
    selector: 'lc-material-management-archive-details',
    templateUrl: './material-management-archive-details.component.html'
})
export class MaterialManagementArchiveDetailsComponent implements OnInit, OnDestroy {

    private destroy$: Subject<boolean> = new Subject<boolean>();
    private id: string;

    public displayData: LegacyMaterialManagementHistory = new LegacyMaterialManagementHistory();
    public isLoading: boolean;
    public organizationName: string;

    constructor(private transition: Transition,
                private navigationService: StateNavigationService,
                private legacyDmlssHistoryService: LegacyDmlssHistoryService,
                private legacyDmlssHistoryApiService: LegacyDmlssHistoryApiService) {
    }

    public ngOnInit(): void {
        if (this.transition.params()) {
            this.id = this.transition.params().id;

            if (this.id) {
                this.loadDetails();
            } else {
                this.navigationService.navigateToState(RouteUtilitiesConstants.TRANSACTION_HISTORY_SHELL);
            }

        }
    }

    public ngOnDestroy(): void {
        this.destroy$.next(true);
        this.destroy$.complete();
    }

    private loadDetails() {
        if (this.id) {
            this.legacyDmlssHistoryApiService.getMaterielManagementArchiveTransactionDetailResultById(this.id)
                .pipe(
                    finalize(() => {
                        this.isLoading = false;
                    }),
                    takeUntil(this.destroy$)).subscribe(response => {
                this.displayData = response;
                this.setTransactionCodeDescription();

                if (this.displayData.dodaac) {
                    this.getArchiveOrganizationByIdentifier(this.displayData.dodaac);
                }

            });
        }
    }

    private getArchiveOrganizationByIdentifier(identifier: string) {
        this.legacyDmlssHistoryApiService.getArchiveOrganizationByIdentifier(identifier)
            .pipe(takeUntil(this.destroy$))
            .subscribe(data => {
                if (data && data.name && data.identifier) {
                    this.organizationName  = this.legacyDmlssHistoryService.getArchiveOrgDisplayName(data.name, data.identifier);
                }
            });
    }

    private setTransactionCodeDescription() {
        if (this.displayData && this.displayData.transactionCode) {
            this.legacyDmlssHistoryApiService.getLegacyTransactionCode(this.displayData.transactionCode)
                .pipe(takeUntil(this.destroy$))
                .subscribe(code => {
                    this.displayData.transactionCodeDescription = code.transactionCodeDescription;
                });
        }
    }

    public goBack() {
        this.navigationService.navigateToState(RouteUtilitiesConstants.TRANSACTION_HISTORY_SHELL);
    }

}
