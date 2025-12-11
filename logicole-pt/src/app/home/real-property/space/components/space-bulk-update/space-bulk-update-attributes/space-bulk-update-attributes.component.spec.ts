import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceBulkUpdateAttributesComponent} from './space-bulk-update-attributes.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {SpaceService} from '../../../../services/space.service';
import {SpaceServiceMock} from '../../../../services/space.service.mock';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {SpaceBulkUpdateServiceMock} from '../../../../services/space-bulk-update.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {SpaceLookupService} from '../../../../services/space-lookup.service';
import {SpaceLookupServiceMock} from '../../../../services/space-lookup.service.mock';

describe('SpaceBulkUpdateAttributesComponent', () => {
  let component: SpaceBulkUpdateAttributesComponent;
  let fixture: ComponentFixture<SpaceBulkUpdateAttributesComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot()
      ],
      declarations: [SpaceBulkUpdateAttributesComponent],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: SpaceLookupService, useClass: SpaceLookupServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: SpaceBulkUpdateService, useClass: SpaceBulkUpdateServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceBulkUpdateAttributesComponent);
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
