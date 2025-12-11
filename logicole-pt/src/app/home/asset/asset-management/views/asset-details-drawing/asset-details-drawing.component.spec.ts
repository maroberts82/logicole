import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {AssetDetailsDrawingComponent} from './asset-details-drawing.component';
import {AssetApiService} from '../../services/asset-api.service';
import {AssetApiServiceMock} from '../../services/asset-api.service.mock';
import {AssetService} from '../../services/asset.service';
import {AssetServiceMock} from '../../services/asset.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';

describe('AssetDetailsDrawingComponent', () => {
  let component: AssetDetailsDrawingComponent;
  let fixture: ComponentFixture<AssetDetailsDrawingComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        AssetDetailsDrawingComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: AssetService, useClass: AssetServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssetDetailsDrawingComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
