// src/EmployeeComponents/AssistantPage/AssistantPage.js
import React from "react";
import {Container} from "react-bootstrap";
import {LogOutButton} from "../../AdditionalComponents/LogOutBtn/LogOutButton";
import AppBar from "@material-ui/core/AppBar";
import TabPanel from "../../AdditionalComponents/TabPanel/TabPanel";
import DeleteAccountComponent from "../DoctorPage/DoctorPageComponents/DeleteAccountComponent";
import EditDataFormComponent from "./AssistantPageComponents/EditDataFormComponent";
import AssistantInfoComponent from "./AssistantPageComponents/AssistantInfoComponent";
import {StylesTab, StylesTabs} from "../../AdditionalComponents/CustomTab/StylesTab";
import TabCustomTypography from "../../AdditionalComponents/CustomTypography/TypesOfCustomTypography/TabCustomTypography";
import AppointmentForm from "../../Appointment/AppointmentForm";

export const styleForMainDiv = { margin: "30px" };
export const styleForMainContainer = { marginTop: "50px" };

const AssistantPage = (props) => {
  const {
    assistantPageState,
    userInformation,
    onClickChangeTabPanel,
    fetchForChangeUserInformation,
    fetchForDeleteAccount,
  } = props;

  return (
    <div style={styleForMainDiv}>
      <div>
        <LogOutButton />
      </div>
      <div>
        <Container style={styleForMainContainer}>
          <AppBar position="static">
            <StylesTabs
              value={assistantPageState.componentToShow}
              onChange={onClickChangeTabPanel}
              variant="scrollable"
              scrollButtons="auto"
            >

               <StylesTab
                label={<TabCustomTypography primaryLabel={"Create Appointment"} />}
              />
              
              <StylesTab
                label={<TabCustomTypography primaryLabel={"User Information"} />}
              />
              <StylesTab
                label={<TabCustomTypography primaryLabel={"Edit User Information"} />}
              />
              <StylesTab
                label={<TabCustomTypography primaryLabel={"Delete Account"} />}
              />
            </StylesTabs>
          </AppBar>

          <TabPanel value={assistantPageState.componentToShow} index={0}>
            <AppointmentForm/>
          </TabPanel>

          <TabPanel value={assistantPageState.componentToShow} index={1}>
            <AssistantInfoComponent
              assistantInformation={assistantPageState.assistantInformation}
            />
          </TabPanel>
          <TabPanel value={assistantPageState.componentToShow} index={2}>
            <EditDataFormComponent
              fetchRequest={fetchForChangeUserInformation}
              userInformation={userInformation}
            />
          </TabPanel>
          <TabPanel value={assistantPageState.componentToShow} index={3}>
            <DeleteAccountComponent fetchRequest={fetchForDeleteAccount} />
          </TabPanel>
        </Container>
      </div>
    </div>
  );
};

export default AssistantPage;
