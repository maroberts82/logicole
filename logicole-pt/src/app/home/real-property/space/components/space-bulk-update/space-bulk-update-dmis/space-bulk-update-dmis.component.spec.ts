import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceBulkUpdateDmisComponent} from './space-bulk-update-dmis.component';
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
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../../services/real-property-lookup-api.service.mock';

describe('SpaceBulkUpdateDmisComponent', () => {
  let component: SpaceBulkUpdateDmisComponent;
  let fixture: ComponentFixture<SpaceBulkUpdateDmisComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot()
      ],
      declarations: [SpaceBulkUpdateDmisComponent],
      providers: [
        LoggerService,
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: SpaceBulkUpdateService, useClass: SpaceBulkUpdateServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceBulkUpdateDmisComponent);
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
