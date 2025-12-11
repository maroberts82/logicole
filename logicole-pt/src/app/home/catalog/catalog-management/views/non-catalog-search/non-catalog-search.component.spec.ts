import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LoggerService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NonCatalogSearchComponent} from './non-catalog-search.component';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {SearchUtilityServiceMock} from '../../../../../services/search-utility.service.mock';

describe('NonCatalogSearchComponent', () => {
  let component: NonCatalogSearchComponent;
  let fixture: ComponentFixture<NonCatalogSearchComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule.forRoot(), HttpTestModule.forRoot(), NavigationTestModule.forRoot(),
        ToastrModule.forRoot()],
      declarations: [NonCatalogSearchComponent],
      providers: [
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        SidePanelService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(NonCatalogSearchComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
