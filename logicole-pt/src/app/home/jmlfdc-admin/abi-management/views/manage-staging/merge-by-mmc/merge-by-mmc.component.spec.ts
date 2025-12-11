import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MergeByMmcComponent} from './merge-by-mmc.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {AbiStagingJoinManagementApiService} from '../../../services/abi-staging-join-management-api.service';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {of} from 'rxjs';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AuthenticationService, StateNavigationService} from '../../../../../../services/core';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {LoaderService} from '../../../../../../services/loader.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';

describe('MergeByMmcComponent', () => {
  let component: MergeByMmcComponent;
  let fixture: ComponentFixture<MergeByMmcComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        MergeByMmcComponent
      ],
      providers: [
        AbiStagingJoinManagementApiService, LoggerService,
        HttpClient, HttpHandler, LoaderService,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const abiStagingJoinManagementService = TestBed.inject(AbiStagingJoinManagementApiService);
    spyOn(abiStagingJoinManagementService, 'getMergePossibilitiesByMmc').and.returnValue(of([]));
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(MergeByMmcComponent);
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
