import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {MoveRecordsToProductionComponent} from './move-records-to-production.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NotificationService,} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {AuthoritativeAssemblageStagingService} from '../../../services/authoritative-assemblage-staging.service';
import {AuthoritativeAssemblageStagingApiService} from '../../../services/authoritative-assemblage-staging-api.service';
import {AssemblageApiService} from '../../../services/assemblage-api.service';
import {AuthoritativeAssemblageStagingApiServiceMock} from '../../../services/authoritative-assemblage-staging-api.service.mock';
import {AuthoritativeAssemblageStagingServiceMock} from '../../../services/authoritative-assemblage-staging.service.mock';
import {AssemblageApiServiceMock} from '../../../services/assemblage-api.service.mock';

describe('MoveRecordsToProductionComponent', () => {
  let component: MoveRecordsToProductionComponent;
  let fixture: ComponentFixture<MoveRecordsToProductionComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [],
      declarations: [MoveRecordsToProductionComponent],
      providers: [
        LoggerService,
        {provide: AuthoritativeAssemblageStagingApiService, useClass: AuthoritativeAssemblageStagingApiServiceMock},
        {provide: AuthoritativeAssemblageStagingService, useClass: AuthoritativeAssemblageStagingServiceMock},
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MoveRecordsToProductionComponent);
    component = fixture.componentInstance;
    component.approvedAuthoritativeAssemblagesDataWrapper.populateDataList = function(){};
    component.approvedAuthoritativeAssemblagesDataWrapper.recordCount = 10;
    component.authoritativeAssemblageStagingService.displayedAssemblageSearchSummaries = [];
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
