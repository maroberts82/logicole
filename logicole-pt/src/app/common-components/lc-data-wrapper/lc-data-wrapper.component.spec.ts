import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LcDataWrapperComponent, LcExportFileComponent, LcLoadingIconComponent, LcSortByComponent} from '@lc-common-components';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LcDataWrapperTableComponent} from './lc-data-wrapper-table/lc-data-wrapper-table.component';

describe('LcDataWrapperComponent', () => {
  let component: LcDataWrapperComponent;
  let fixture: ComponentFixture<LcDataWrapperComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        LcDataWrapperComponent,
        LcExportFileComponent,
        LcSortByComponent,
        LcLoadingIconComponent,
        LcDataWrapperTableComponent
      ],
      providers: [LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcDataWrapperComponent);
    component = fixture.componentInstance;
    component.dataList = [
      {one: 'one', two: 'two'},
      {one: 'one', two: 'two'}
    ];
    component.settings = {
      id: 'componentId',
      title: 'Test Title',
      paginationSettings : {
        itemsPerPage : 10
      }
    };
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
