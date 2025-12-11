import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NomenclatureViewFilterComponent} from './nomenclature-view-filter.component';
import {LoggerService, LoginService, ProfileApiService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ServicesModule} from '../../../../../../services/services.module';
import {ToastrModule} from 'ngx-toastr';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {LoginServiceMock} from '../../../../../home-components/my-profile.component.spec';

describe('DeviceViewFilterComponent', () => {
  let component: NomenclatureViewFilterComponent;
  let fixture: ComponentFixture<NomenclatureViewFilterComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [NomenclatureViewFilterComponent],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        ProfileApiService
      ]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NomenclatureViewFilterComponent);
    component = fixture.componentInstance;
    component.selectedValue = 0;
    component.viewOptions = [
      {
        id: 'allRecordsViewOption',
        label: 'All Records',
        value: 0,
        title: 'Click to view All Manufacturer Records in the search results',
        displayed: true
      },
      {
        id: 'activeInEcriOption',
        label: 'In ECRI',
        value: 1,
        title: 'Click to view In Active ECRI Records in the search results',
        displayed: true
      },
      {
        id: 'centrallyManagedViewOption',
        label: 'Centrally Managed',
        value: 2,
        title: 'Click to view Centrally Managed Manufacturer Records in the search results',
        displayed: true
      }
    ];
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
