import { waitForAsync, ComponentFixture, TestBed } from '@angular/core/testing';

import { ProgressTimelineComponent } from './progress-timeline.component';
import {UserRequestManagementService} from '../../services/user-request-management.service';
import {UserRequestManagementServiceMock} from '../../services/user-request-management-service.mock';

describe('ProgressTimelineComponent', () => {
  let component: ProgressTimelineComponent;
  let fixture: ComponentFixture<ProgressTimelineComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ ProgressTimelineComponent ],
      providers: [
        {provide: UserRequestManagementService, useClass: UserRequestManagementServiceMock}
        ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProgressTimelineComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
