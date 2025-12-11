import { TestBed } from '@angular/core/testing';

import { InvReplenishmentService } from './inv-replenishment.service';
import {HttpTestModule} from '@lc-test-modules';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';

describe('InvReplenishmentService', () => {
  let service: InvReplenishmentService;

    beforeEach(() => {
      TestBed.configureTestingModule({
        imports: [
          HttpTestModule.forRoot()
        ],
        providers: [
          LoggerService,
          {provide: NotificationService, useClass: NotificationServiceMock},
        ]
      });

    service = TestBed.inject(InvReplenishmentService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});



