import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {Configuration, ConfigurationGroup} from '@lc-app-models';
import {SystemConfigurationService} from '../../../../../services/system-configuration.service';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {UtilService} from '../../../../../services/util.service';


@Component({
  selector: 'lc-configuration-group',
  templateUrl: './configuration-group.component.html',
})
export class ConfigurationGroupComponent implements OnInit {

  // private _selectedConfig: Configuration;
  public selectedConfiguration: Configuration = new Configuration();

  public allowUserSystemEdits: boolean = false;

  @Input()
  public configurationGroup: ConfigurationGroup;

  @Input()
  public groupIndex: number;

  public showAddUpdateCard: boolean = false;

  @Input()
  public formTitle: string;

  @Output()
  public configurationUpdated: EventEmitter<Configuration> = new EventEmitter();

  constructor(
    private systemConfigurationService: SystemConfigurationService,
    private utilService: UtilService,
    private permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.allowUserSystemEdits = this.permissionService.checkElements(ElementConstants.EDIT_USER_SYSTEM_CONFIGURATIONS);
  }

  public trackConfigurations(index: number, configuration: Configuration) {

    return configuration.id;
  }

  public saveConfiguration() {
    this.selectedConfiguration.owner = this.configurationGroup.owner;
    this.systemConfigurationService.addUpdateConfiguration(this.selectedConfiguration).subscribe((data) => {
      this.formTitle = '';
      this.showAddUpdateCard = false;
      this.configurationUpdated.emit(data);

      this.selectedConfiguration = null;
    });

  }

  public editConfiguration(configuration: Configuration) {
    this.formTitle = 'Update Configuration';
    this.selectedConfiguration = this.utilService.deepCopy(configuration);
    this.showAddUpdateCard = true;
  }

  public cancelAddEdit() {
    this.formTitle = '';
    this.showAddUpdateCard = false;
    this.selectedConfiguration = null;
  }

}
