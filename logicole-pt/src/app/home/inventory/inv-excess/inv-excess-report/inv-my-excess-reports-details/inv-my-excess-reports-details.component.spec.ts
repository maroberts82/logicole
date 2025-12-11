import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {InvMyExcessReportsDetailsComponent} from './inv-my-excess-reports-details.component';
import {InvExcessApiService} from '../../../services/inv-excess-api.service';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {InvExcessService} from '../../../services/inv-excess.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {InvExcessOfferApiService} from '../../../services/inv-excess-offer-api.service';
import {PipesModule} from '../../../../../pipes/pipes.module';

describe('InvMyExcessReportsDetailsComponent', () => {
  let component: InvMyExcessReportsDetailsComponent;
  let fixture: ComponentFixture<InvMyExcessReportsDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule,
        HttpTestModule.forRoot(),
        ToastrModule.forRoot(),
        NavigationTestModule.forRoot()
      ],
      declarations: [
        InvMyExcessReportsDetailsComponent
      ],
      providers: [
        LoggerService,
        NotificationService,
        ProfileApiService,
        InvExcessService,
        InvExcessApiService,
        InvExcessOfferApiService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvMyExcessReportsDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
