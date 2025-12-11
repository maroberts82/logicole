import {Injectable} from '@angular/core';
import {Consultant} from '../models/consultant.model';
import {SearchInput} from '../../../../models/search-input.model';
import {BehaviorSubject} from 'rxjs';
import {LoaderService} from '../../../../services/loader.service';
import {NotificationService} from '@lc-services/*';
import {UserProfile} from '@lc-app-models';
import {UserProfileRef} from '../../../../models/user-profile-ref.model';
import {ConsultantDropdownOption} from '../models/consultant-dropdown-option.model';

@Injectable()
export class ConsultantService {
  public refreshConsultantSearch$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public editingAnyComponent: boolean = false;
  public selectedConsultant: Consultant = new Consultant();

  public consultantSearchRecords: Array<Consultant> = [];
  public displayedConsultantSearchResults: Array<Consultant> = [];
  public searchInput: SearchInput = new SearchInput();

  constructor(protected loaderService: LoaderService,
              public notificationService: NotificationService) {
  }

  public setSelectedConsultant(consultant: Consultant): void {
    this.selectedConsultant = new Consultant(consultant);
  }

  public buildConsultantDropdownOptions(consultants?: UserProfile[]): ConsultantDropdownOption[] {
    const consultantProfileOptions: ConsultantDropdownOption[] = [];

    consultants.forEach((consultant: UserProfile) => {
      consultantProfileOptions.push(new ConsultantDropdownOption({
        id: consultant.id,
        email: consultant.email,
        phoneNumber: consultant.phoneNumbers[0].value,
        fullName: consultant.lastName + ', ' + consultant.firstName
      }));
    });
    return consultantProfileOptions;
  }

  public setNameAndContactFields(selectedConsultantProfile: ConsultantDropdownOption, consultant: Consultant): Consultant {
    if (selectedConsultantProfile) {
      consultant.userProfileRef.id = selectedConsultantProfile.id;
      consultant.userProfileRef.fullName = selectedConsultantProfile.fullName ? selectedConsultantProfile.fullName : '';
      consultant.email = selectedConsultantProfile.email ? selectedConsultantProfile.email : '';
      consultant.phoneNumber = selectedConsultantProfile.phoneNumber ? selectedConsultantProfile.phoneNumber : '';
    } else {
      consultant.userProfileRef = new UserProfileRef();
      consultant.email = '';
      consultant.phoneNumber = '';
    }
    return consultant;
  }
}
