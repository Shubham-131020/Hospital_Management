// src/components/EmployeeComponents/AssistantPage/AssistantPageComponents/EditDataFormComponent.js
import {Grid, Typography} from "@material-ui/core";
import {FormForInputUserInformation} from "../../../AdditionalComponents/FormForInputUserInfo/FormForInputUserInformation";
import React from "react";
import ContainerForFormForInputUserInformation
  from "../../../AdditionalComponents/FormForInputUserInfo/ContainerForFormForInputUserInformation";

export const EditDataFormComponent = (props) => {
  const {
    userInformation,
    fetchRequest
  } = props;

  return (
    <Grid item>
      <Typography align="center" variant="h6">
        {/* Proszę uzupełnić lub zmienić tylko te elementy które chcesz zmienić */}
      </Typography>
      <Typography align="center" variant="h6">
        Fill or change only variables which you want to change
      </Typography>
      <br/>
      <ContainerForFormForInputUserInformation
        userInformation     ={userInformation}
        fetchRequest        ={fetchRequest}
        primaryLabel        ="Edit"
        showEmailForm       ={true}
        showPasswordForm    ={true}
        showFirstNameForm   ={true}
        showLastNameForm    ={true}
        // assistants usually don’t have PESEL → comment out if not needed
        // showPeselForm       ={true}
        showPhotoURLForm    ={true}
      >
        {({
            onSubmit,
            showEmailForm,
            showPasswordForm,
            showFirstNameForm,
            showLastNameForm,
            showPeselForm,
            showPhotoURLForm,
            primaryLabel,
            secondaryLabel,
            submitButtonAvailable,
            validation,
            handleChange,
            setIsCorrectInputInForms,
            userInformation
          }) => (
          <FormForInputUserInformation
            onSubmit={onSubmit}
            primaryLabel={primaryLabel}
            secondaryLabel={secondaryLabel}
            showEmailForm={showEmailForm}
            showPasswordForm={showPasswordForm}
            showFirstNameForm={showFirstNameForm}
            showLastNameForm={showLastNameForm}
            showPeselForm={showPeselForm}
            showPhotoURLForm={showPhotoURLForm}
            submitButtonAvailable={submitButtonAvailable}
            validation={validation}
            handleChange={handleChange}
            setIsCorrectInputInForms={setIsCorrectInputInForms}
            userInformation={userInformation}
          />
        )}
      </ContainerForFormForInputUserInformation>
    </Grid>
  );
};

export default EditDataFormComponent;