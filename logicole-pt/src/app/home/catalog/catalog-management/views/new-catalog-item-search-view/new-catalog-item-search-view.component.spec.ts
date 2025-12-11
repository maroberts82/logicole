import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {LoggerService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LcSelectInputComponent, LcTextAreaInputComponent, LcTextInputComponent, LcTypeaheadComponent} from '@lc-common-components';
import {LoaderService} from '../../../../../services/loader.service';
import {StorageService} from '../../../../../services/storage.service';
import {WindowService} from '../../../../../services/window.service';
import {NewCatalogItemSearchViewComponent} from './new-catalog-item-search-view.component';


describe('NewCatalogItemSearchViewComponent', () => {
  let component: NewCatalogItemSearchViewComponent;
  let fixture: ComponentFixture<NewCatalogItemSearchViewComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpClientTestingModule,
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule],
      declarations: [
        NewCatalogItemSearchViewComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcTypeaheadComponent,
        LcTextAreaInputComponent,
      ],
      providers: [
        LoggerService,
        LoaderService,
        StorageService,
        WindowService,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(NewCatalogItemSearchViewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
