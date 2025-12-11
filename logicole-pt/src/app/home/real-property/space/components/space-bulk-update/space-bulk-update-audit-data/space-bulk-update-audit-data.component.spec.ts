import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceBulkUpdateAuditDataComponent} from './space-bulk-update-audit-data.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {SpaceService} from '../../../../services/space.service';
import {SpaceServiceMock} from '../../../../services/space.service.mock';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {SpaceBulkUpdateServiceMock} from '../../../../services/space-bulk-update.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {DatePipe} from '@angular/common';

describe('SpaceBulkUpdateAuditDataComponent', () => {
  let component: SpaceBulkUpdateAuditDataComponent;
  let fixture: ComponentFixture<SpaceBulkUpdateAuditDataComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot()
      ],
      declarations: [SpaceBulkUpdateAuditDataComponent],
      providers: [
        LoggerService,
        DatePipe,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: SpaceBulkUpdateService, useClass: SpaceBulkUpdateServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceBulkUpdateAuditDataComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {

      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
