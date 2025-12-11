import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ViewMergeDetailsComponent} from './view-merge-details.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcReadonlyLabelValueComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {AbiStagingWorkflowGraphComponent} from '../../../components/abi-staging-workflow-graph/abi-staging-workflow-graph.component';
import {JoinStaticLabelValueComponent} from '../../../components/join-static-label-value/join-static-label-value.component';
import {JoinStaticLabelListComponent} from '../../../components/join-static-label-list/join-static-label-list.component';
import {JoinStaticPackagingListComponent} from '../../../components/join-static-packaging-list/join-static-packaging-list.component';
import {JoinStaticObjectComponent} from '../../../components/join-static-object/join-static-object.component';
import {JoinPackagingDetailGridComponent} from '../../../components/join-packaging-detail-grid/join-packaging-detail-grid.component';
import {AbiStagingJoinManagementApiService} from '../../../services/abi-staging-join-management-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AuthenticationService, StateNavigationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {AbiStagingJoinManagementApiServiceMock} from '../../../services/abi-staging-join-management-api.service.mock';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';

describe('ViewMergeDetailsComponent', () => {
  let component: ViewMergeDetailsComponent;
  let fixture: ComponentFixture<ViewMergeDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        ViewMergeDetailsComponent,
        AbiStagingWorkflowGraphComponent,
        JoinStaticLabelValueComponent,
        JoinStaticLabelListComponent,
        JoinStaticPackagingListComponent,
        JoinStaticObjectComponent,
        JoinPackagingDetailGridComponent,
        LcButtonComponent,
        LcReadonlyLabelValueComponent
      ],
      providers: [
        LoggerService,
        {provide: AbiStagingJoinManagementApiService, useClass: AbiStagingJoinManagementApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ViewMergeDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
