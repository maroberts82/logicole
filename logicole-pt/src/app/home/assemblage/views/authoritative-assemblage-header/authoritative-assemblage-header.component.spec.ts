import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {AuthoritativeAssemblageHeaderComponent} from './authoritative-assemblage-header.component';
import {AuthoritativeAssemblage} from '../../models/authoritative-assemblage.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AuthoritativeAssemblageStagingService} from '../../services/authoritative-assemblage-staging.service';
import {AuthoritativeAssemblageStagingServiceMock} from '../../services/authoritative-assemblage-staging.service.mock';
import {FormsModule} from '@angular/forms';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';
import {PipesModule} from '../../../../pipes/pipes.module';

describe('AuthoritativeAssemblageHeaderComponent', () => {
  let component: AuthoritativeAssemblageHeaderComponent;
  let fixture: ComponentFixture<AuthoritativeAssemblageHeaderComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule],
      declarations: [AuthoritativeAssemblageHeaderComponent],
      providers: [
        DmlesDatePipe, LoggerService,
        {provide: AuthoritativeAssemblageStagingService, useClass: AuthoritativeAssemblageStagingServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AuthoritativeAssemblageHeaderComponent);
    component = fixture.componentInstance;
    component.authoritativeAssemblage = new AuthoritativeAssemblage({type: 'Standard'} as any);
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

