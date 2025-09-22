// src/components/EmployeeComponents/AssistantPage/AssistantPageComponents/AssistantInfoComponent.js
import {ContainerForUserInformation} from "../../../AdditionalComponents/ContainerForUserInformation/ContainerForUserInformation";
import React from "react";

export const AssistantInfoComponent = (props) => {
  return (
    <ContainerForUserInformation
      {...props}
      userInformation={props.assistantInformation}
      primaryTitleRole={"Assistant"}
      firstName={true}
      lastName={true}
      // add/remove fields depending on what assistant has
      // pesel={true}   // uncomment if assistants also have PESEL
    />
  );
};

export default AssistantInfoComponent;
